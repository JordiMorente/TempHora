using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using WebApiAuth.Data;
using WebApiAuth.Dtos;
using WebApiAuth.Models;
using System.Security.Claims;

namespace WebApiAuth.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    [Authorize]
    public class JornadaLaboralController : ControllerBase
    {
        private readonly AppDbContext _db;

        public JornadaLaboralController(AppDbContext db)
        {
            _db = db;
        }

        private int GetUserEmpresaId() => int.Parse(User.FindFirst("EmpresaId")?.Value ?? "0");
        private string GetUserRole() => User.FindFirst(ClaimTypes.Role)?.Value ?? "USER";

        [HttpGet]
        public async Task<ActionResult<IEnumerable<JornadaLaboral>>> GetJornadas([FromQuery] int? empresaId = null)
        {
            var role = GetUserRole();
            var empId = GetUserEmpresaId();

            IQueryable<JornadaLaboral> query = _db.JornadasLaborales.Include(j => j.Detalles).Include(j => j.Excepciones);

            if (role != "SUPER")
            {
                query = query.Where(j => j.EmpresaId == empId);
            }
            else if (empresaId.HasValue && empresaId.Value > 0)
            {
                query = query.Where(j => j.EmpresaId == empresaId.Value);
            }

            return await query.ToListAsync();
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<JornadaLaboral>> GetJornada(int id)
        {
            var role = GetUserRole();
            var empId = GetUserEmpresaId();

            var jornada = await _db.JornadasLaborales
                .Include(j => j.Detalles)
                .Include(j => j.Excepciones)
                .FirstOrDefaultAsync(j => j.Id == id);

            if (jornada == null) return NotFound();

            if (role != "SUPER" && jornada.EmpresaId != empId)
                return Forbid();

            return jornada;
        }

        [HttpPost]
        public async Task<ActionResult<JornadaLaboral>> CreateJornada([FromBody] NewJornadaLaboralDto dto)
        {
            var role = GetUserRole();
            if (role != "SUPER" && role != "ADMIN") return Forbid();

            var empId = role == "SUPER" ? dto.EmpresaId : GetUserEmpresaId();

            var jornada = new JornadaLaboral
            {
                Nombre = dto.Nombre,
                EmpresaId = empId
            };

            if (dto.Detalles != null && dto.Detalles.Count > 0)
            {
                foreach (var d in dto.Detalles)
                {
                    jornada.Detalles.Add(new JornadaLaboralMes
                    {
                        Mes = d.Mes,
                        LunesHoras = d.LunesHoras,
                        MartesHoras = d.MartesHoras,
                        MiercolesHoras = d.MiercolesHoras,
                        JuevesHoras = d.JuevesHoras,
                        ViernesHoras = d.ViernesHoras,
                        SabadoHoras = d.SabadoHoras,
                        DomingoHoras = d.DomingoHoras
                    });
                }
            }
            else
            {
                // Crear 12 meses por defecto
                for (int m = 1; m <= 12; m++)
                {
                    jornada.Detalles.Add(new JornadaLaboralMes { Mes = m });
                }
            }

            // Gestionar Excepciones
            if (dto.Excepciones != null)
            {
                foreach (var eDto in dto.Excepciones)
                {
                    jornada.Excepciones.Add(new JornadaLaboralExcepcion
                    {
                        Fecha = eDto.Fecha.Date,
                        Horas = eDto.Horas,
                        Motivo = eDto.Motivo
                    });
                }
            }

            _db.JornadasLaborales.Add(jornada);
            await _db.SaveChangesAsync();

            return CreatedAtAction(nameof(GetJornada), new { id = jornada.Id }, new { id = jornada.Id, nombre = jornada.Nombre });
        }

        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateJornada(int id, [FromBody] JornadaLaboralDto dto)
        {
            var role = GetUserRole();
            if (role != "SUPER" && role != "ADMIN") return Forbid();

            var empId = GetUserEmpresaId();
            var jornada = await _db.JornadasLaborales
                .Include(j => j.Detalles)
                .Include(j => j.Excepciones)
                .FirstOrDefaultAsync(j => j.Id == id);

            if (jornada == null) return NotFound();
            if (role != "SUPER" && jornada.EmpresaId != empId) return Forbid();

            jornada.Nombre = dto.Nombre;
            if (role == "SUPER") jornada.EmpresaId = dto.EmpresaId;

            if (dto.Detalles != null)
            {
                foreach (var dDto in dto.Detalles)
                {
                    var existing = jornada.Detalles.FirstOrDefault(det => det.Mes == dDto.Mes);
                    if (existing != null)
                    {
                        existing.LunesHoras = dDto.LunesHoras;
                        existing.MartesHoras = dDto.MartesHoras;
                        existing.MiercolesHoras = dDto.MiercolesHoras;
                        existing.JuevesHoras = dDto.JuevesHoras;
                        existing.ViernesHoras = dDto.ViernesHoras;
                        existing.SabadoHoras = dDto.SabadoHoras;
                        existing.DomingoHoras = dDto.DomingoHoras;
                    }
                    else
                    {
                        jornada.Detalles.Add(new JornadaLaboralMes
                        {
                            Mes = dDto.Mes,
                            LunesHoras = dDto.LunesHoras,
                            MartesHoras = dDto.MartesHoras,
                            MiercolesHoras = dDto.MiercolesHoras,
                            JuevesHoras = dDto.JuevesHoras,
                            ViernesHoras = dDto.ViernesHoras,
                            SabadoHoras = dDto.SabadoHoras,
                            DomingoHoras = dDto.DomingoHoras
                        });
                    }
                }
            }

            // Gestionar Excepciones
            if (dto.Excepciones != null)
            {
                _db.JornadaLaboralExcepciones.RemoveRange(jornada.Excepciones);
                foreach (var eDto in dto.Excepciones)
                {
                    jornada.Excepciones.Add(new JornadaLaboralExcepcion
                    {
                        Fecha = eDto.Fecha.Date,
                        Horas = eDto.Horas,
                        Motivo = eDto.Motivo
                    });
                }
            }

            await _db.SaveChangesAsync();
            return Ok(new { message = "Jornada actualizada con éxito" });
        }

        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteJornada(int id)
        {
            var role = GetUserRole();
            if (role != "SUPER" && role != "ADMIN") return Forbid();

            var empId = GetUserEmpresaId();
            var jornada = await _db.JornadasLaborales.FindAsync(id);

            if (jornada == null) return NotFound();
            if (role != "SUPER" && jornada.EmpresaId != empId) return Forbid();

            _db.JornadasLaborales.Remove(jornada);
            await _db.SaveChangesAsync();

            return NoContent();
        }
    }
}
