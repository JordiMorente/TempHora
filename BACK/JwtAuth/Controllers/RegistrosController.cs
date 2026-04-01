using System;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using WebApiAuth.Data;
using WebApiAuth.Dtos;
using WebApiAuth.Models;

namespace WebApiAuth.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class RegistrosController : ControllerBase
    {
        private readonly AppDbContext _context;

        public RegistrosController(AppDbContext context)
        {
            _context = context;
        }

        [HttpGet("{usuarioId}")]
        public async Task<IActionResult> GetRegistrosUsuario(int usuarioId, [FromQuery] DateTime? from = null, [FromQuery] DateTime? to = null, [FromQuery] string lang = "es")
        {
            var query = _context.Registros.Where(r => r.UsuarioId == usuarioId);
            return await ExecQuery(query, from, to, lang);
        }

        [HttpGet("Empresa/{empresaId}")]
        public async Task<IActionResult> GetRegistrosEmpresa(int empresaId, [FromQuery] DateTime? from = null, [FromQuery] DateTime? to = null, [FromQuery] string lang = "es")
        {
            var query = _context.Registros.Where(r => r.EmpresaId == empresaId);
            return await ExecQuery(query, from, to, lang);
        }

        [HttpGet("All")]
        public async Task<IActionResult> GetRegistrosAll([FromQuery] DateTime? from = null, [FromQuery] DateTime? to = null, [FromQuery] string lang = "es")
        {
            var query = _context.Registros.AsQueryable();
            return await ExecQuery(query, from, to, lang);
        }

        private async Task<IActionResult> ExecQuery(IQueryable<Registro> query, DateTime? from, DateTime? to, string lang)
        {
            if (from.HasValue)
            {
                // Ampliamos el rango de búsqueda 1 día para capturar desfases UTC/Local
                var widenedFrom = from.Value.Date.AddDays(-1);
                query = query.Where(r => r.FechaHoraModificada >= widenedFrom);
            }

            if (to.HasValue)
            {
                // Ampliamos el rango de búsqueda para capturar desfases UTC/Local
                var widenedTo = to.Value.Date.Date.AddDays(2).AddTicks(-1);
                query = query.Where(r => r.FechaHoraModificada <= widenedTo);
            }

            var registros = await query
                .Include(r => r.Empresa)
                .Include(r => r.Usuario)
                .Include(r => r.Motivo)
                .OrderByDescending(r => r.FechaHoraModificada)
                .ThenBy(r => r.Empresa != null ? r.Empresa.Name : "")
                .ThenBy(r => r.Usuario != null ? r.Usuario.Username : "")
                .ToListAsync();

            var result = registros.Select(r => new
            {
                r.Id,
                r.Tipo,
                FechaHora = DateTime.SpecifyKind(r.FechaHoraModificada, DateTimeKind.Utc),
                FechaHoraOriginal = DateTime.SpecifyKind(r.FechaHoraOriginal, DateTimeKind.Utc),
                Latitud = r.LatitudModificada,
                Longitud = r.LongitudModificada,
                LatitudOriginal = r.LatitudOriginal,
                LongitudOriginal = r.LongitudOriginal,
                r.EmpresaId,
                EmpresaNombre = r.Empresa != null ? r.Empresa.Name : "",
                r.UsuarioId,
                UsuarioNombre = r.Usuario != null ? r.Usuario.Username : "",
                r.MotivoId,
                MotivoTexto = r.Motivo != null ? GetTextoPorIdioma(r.Motivo, lang) : null,
                r.IsNotUpdated
            });

            return Ok(result);
        }

        [HttpPost]
        public async Task<IActionResult> Registrar([FromBody] RegistroRequestDto request)
        {
            var user = await _context.Users.FindAsync(request.UsuarioId);
            if (user == null)
                return NotFound("Usuario no encontrado.");

            var empresa = await _context.Empresa.FindAsync(request.EmpresaId);
            if (empresa == null)
                return NotFound("Empresa no encontrada.");

            // Validar lógica de Entrada/Salida
            var ultimoRegistro = await _context.Registros
                .Where(r => r.UsuarioId == request.UsuarioId)
                .OrderByDescending(r => r.FechaHoraModificada)
                .FirstOrDefaultAsync();

            string tipoNormalizado = request.Tipo.ToLower();

            if (tipoNormalizado == "entrada")
            {
                if (ultimoRegistro != null && ultimoRegistro.Tipo.ToLower() == "entrada")
                {
                    return BadRequest(new { message = "Solo puede hacer salida", code = "ONLY_EXIT" });
                }
            }
            else if (tipoNormalizado == "salida")
            {
                if (ultimoRegistro == null || ultimoRegistro.Tipo.ToLower() == "salida")
                {
                    return BadRequest(new { message = "Solo puede hacer entrada", code = "ONLY_ENTRY" });
                }
            }

            var nuevoRegistro = new Registro
            {
                EmpresaId = user.EmpresaId,
                UsuarioId = user.Id,
                Tipo = tipoNormalizado,
                FechaHoraOriginal = request.FechaHora.ToUniversalTime(),
                FechaHoraModificada = request.FechaHora.ToUniversalTime(),
                LatitudOriginal = request.Latitud,
                LongitudOriginal = request.Longitud,
                LatitudModificada = request.Latitud,
                LongitudModificada = request.Longitud,
                MotivoId = request.MotivoId
            };

            _context.Registros.Add(nuevoRegistro);
            await _context.SaveChangesAsync();

            return Ok(new { message = "Registro guardado correctamente.", id = nuevoRegistro.Id });
        }

        [HttpPut("{id}")]
        public async Task<IActionResult> ActualizarRegistro(int id, [FromBody] ActualizarRegistroDto dto)
        {
            var registro = await _context.Registros.FindAsync(id);
            if (registro == null) return NotFound("Registro no encontrado.");

            registro.FechaHoraModificada = dto.FechaHora.ToUniversalTime();
            if (!string.IsNullOrEmpty(dto.Latitud)) registro.LatitudModificada = dto.Latitud;
            if (!string.IsNullOrEmpty(dto.Longitud)) registro.LongitudModificada = dto.Longitud;
            registro.MotivoId = dto.MotivoId;
            registro.IsNotUpdated = dto.IsNotUpdated;
            if (!string.IsNullOrEmpty(dto.Tipo)) registro.Tipo = dto.Tipo.ToLower();

            await _context.SaveChangesAsync();

            return Ok(new { message = "Registro actualizado correctamente." });
        }

        [HttpPost("BulkVerify")]
        public async Task<IActionResult> BulkVerify([FromBody] List<int> ids)
        {
            if (ids == null || !ids.Any()) return BadRequest("No se proporcionaron IDs.");

            // Use raw SQL to bypass Pomelo "Primitive collections not supported" error
            // Executes: UPDATE `REGISTROS` SET `IsNotUpdated` = 1 WHERE `Id` IN (1,2,3,...)
            var idList = string.Join(",", ids);
            var affected = await _context.Database.ExecuteSqlRawAsync(
                $"UPDATE temphora.registros SET `IsNotUpdated` = 1 WHERE `Id` IN ({idList})");

            return Ok(new { message = $"{affected} registros verificados correctamente." });
        }

        [HttpGet("AnnualSummary/{usuarioId}/{year}")]
        public async Task<IActionResult> GetAnnualSummary(int usuarioId, int year)
        {
            var from = new DateTime(year, 1, 1, 0, 0, 0, DateTimeKind.Utc);
            var to = new DateTime(year, 12, 31, 23, 59, 59, DateTimeKind.Utc);

            var registros = await _context.Registros
                .Where(r => r.UsuarioId == usuarioId && r.FechaHoraModificada >= from && r.FechaHoraModificada <= to)
                .OrderBy(r => r.FechaHoraModificada)
                .ToListAsync();

            double totalSeconds = 0;
            Registro? entradaValida = null;

            foreach (var r in registros)
            {
                if (r.Tipo.ToLower() == "entrada")
                {
                    entradaValida = r;
                }
                else if (r.Tipo.ToLower() == "salida" && entradaValida != null)
                {
                    totalSeconds += (r.FechaHoraModificada - entradaValida.FechaHoraModificada).TotalSeconds;
                    entradaValida = null;
                }
            }

            // --- NUEVO: Incluir horas de conceptos (Bajas, etc) como horas trabajadas ---
            var conceptHours = await _context.UserConcepts
                .Include(c => c.Concepto)
                .Where(c => c.UsuarioId == usuarioId && c.Date.Year == year)
                .SumAsync(c => c.Concepto != null ? c.Concepto.Horas : 0);

            var goal = await _context.UserAnnualHours
                .Where(h => h.UserId == usuarioId && h.Year == year)
                .Select(h => h.TotalHours)
                .FirstOrDefaultAsync();

            var realized = Math.Round((decimal)(totalSeconds / 3600.0) + (decimal)conceptHours, 2);
            var extra = Math.Max(0m, realized - (decimal)goal);

            return Ok(new
            {
                Year = year,
                TotalHoursRealized = realized,
                TotalHoursGoal = goal,
                TotalHoursExtra = extra
            });
        }

        private string GetTextoPorIdioma(Motivo m, string lang)
        {
            return lang.ToLower() switch
            {
                "ca" => m.Texto_CA,
                "en" => m.Texto_EN,
                "eu" => m.Texto_EU,
                "gl" => m.Texto_GL,
                "fr" => m.Texto_FR,
                "it" => m.Texto_IT,
                _ => m.Texto_ES
            };
        }
    }

    public class ActualizarRegistroDto 
    {
        public DateTime FechaHora { get; set; }
        public string? Latitud { get; set; }
        public string? Longitud { get; set; }
        public int? MotivoId { get; set; }
        public bool IsNotUpdated { get; set; }
        public string? Tipo { get; set; }
    }
}
