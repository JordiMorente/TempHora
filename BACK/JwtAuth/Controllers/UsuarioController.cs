using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using WebApiAuth.Data;
using WebApiAuth.Dtos;
using WebApiAuth.Models;

namespace WebApiAuth.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    [Authorize]
    public class UsuarioController : ControllerBase
    {
        private readonly AppDbContext _db;
        private readonly Microsoft.AspNetCore.Identity.IPasswordHasher<User> _passwordHasher;

        public UsuarioController(AppDbContext db, Microsoft.AspNetCore.Identity.IPasswordHasher<User> passwordHasher)
        {
            _db = db;
            _passwordHasher = passwordHasher;
        }

        [HttpGet]
        public async Task<IActionResult> GetUsuarios()
        {
            var Users = await _db.Users
                .Include(u => u.JornadaLaboral)
                .ThenInclude(j => j.Detalles)
                .Include(u => u.JornadaLaboral)
                .ThenInclude(j => j.Excepciones)
                .Select(u => new {
                    u.Id,
                    u.Username,
                    u.Email,
                    u.Role,
                    u.EmpresaId,
                    u.Date_Created,
                    u.BiometricToken,
                    u.IsNotActive,
                    u.Language,
                    u.Jornada_Type,
                    u.Jornada_Start_Week,
                    u.Jornada_End_Week,
                    u.JornadaLaboralId,
                    JornadaLaboral = u.JornadaLaboral != null ? new {
                        u.JornadaLaboral.Id,
                        u.JornadaLaboral.Nombre,
                        Detalles = u.JornadaLaboral.Detalles.Select(d => new {
                            d.Mes, d.LunesHoras, d.MartesHoras, d.MiercolesHoras, d.JuevesHoras, d.ViernesHoras, d.SabadoHoras, d.DomingoHoras
                        }).ToList(),
                        Excepciones = u.JornadaLaboral.Excepciones.Select(e => new {
                            e.Id, e.Fecha, e.Horas, e.Motivo
                        }).ToList()
                    } : null,
                    u.LunesHoras,
                    u.MartesHoras,
                    u.MiercolesHoras,
                    u.JuevesHoras,
                    u.ViernesHoras,
                    u.SabadoHoras,
                    u.DomingoHoras
                })
                .ToListAsync();
            return Ok(Users);
        }

        [HttpGet("{id}")]
        public async Task<IActionResult> GetUsuario(int id)
        {
            var user = await _db.Users
                .Include(u => u.JornadaLaboral)
                .ThenInclude(j => j.Detalles)
                .Include(u => u.JornadaLaboral)
                .ThenInclude(j => j.Excepciones)
                .FirstOrDefaultAsync(u => u.Id == id);

            if (user == null) return NotFound();

            return Ok(new {
                user.Id,
                user.Username,
                user.Email,
                user.Role,
                user.EmpresaId,
                user.Date_Created,
                user.BiometricToken,
                user.IsNotActive,
                user.Language,
                user.Jornada_Type,
                user.Jornada_Start_Week,
                user.Jornada_End_Week,
                user.JornadaLaboralId,
                JornadaLaboral = user.JornadaLaboral != null ? new {
                    user.JornadaLaboral.Id,
                    user.JornadaLaboral.Nombre,
                    Detalles = user.JornadaLaboral.Detalles.Select(d => new {
                        d.Mes, d.LunesHoras, d.MartesHoras, d.MiercolesHoras, d.JuevesHoras, d.ViernesHoras, d.SabadoHoras, d.DomingoHoras
                    }).ToList(),
                    Excepciones = user.JornadaLaboral.Excepciones.Select(e => new {
                        e.Id, e.Fecha, e.Horas, e.Motivo
                    }).ToList()
                } : null,
                user.LunesHoras,
                user.MartesHoras,
                user.MiercolesHoras,
                user.JuevesHoras,
                user.ViernesHoras,
                user.SabadoHoras,
                user.DomingoHoras
            });
        }

        [HttpGet("PublicList/{email}")]
        [AllowAnonymous]
        public async Task<IActionResult> GetPublicUsuarios(string email)
        {
            var user = await _db.Users.FirstOrDefaultAsync(u => u.Email.ToLower() == email.ToLower());
            if (user == null) return NotFound(new { message = "Compañía no encontrada para este email" });

            var users = await _db.Users
                .Where(u => u.EmpresaId == user.EmpresaId && !u.IsNotActive)
                .Select(u => new {
                    u.Id,
                    u.Username,
                    u.Email,
                    u.Language
                })
                .ToListAsync();
            return Ok(users);
        }

        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateUsuario(int id, [FromBody] UpdateUsuarioDto updateDto)
        {
            // Buscar la empresa por ID
            var User = await _db.Users.FindAsync(id);

            if (User == null)
                return NotFound(new { message = "Usuario no encontrado" });

            // Actualizar campos
            User.Username = updateDto.Username;
            User.Email = updateDto.Email;
            User.Role = updateDto.Role;
            User.IsNotActive = updateDto.IsNotActive;
            
            // Actualizar PIN hasheado si viene en el DTO
            if (!string.IsNullOrEmpty(updateDto.Pin))
            {
                User.Pin = _passwordHasher.HashPassword(User, updateDto.Pin);
            }

            if (!string.IsNullOrEmpty(updateDto.Password))
            {
                User.PasswordHash = _passwordHasher.HashPassword(User, updateDto.Password);
            }

            if (!string.IsNullOrEmpty(updateDto.Language))
            {
                User.Language = updateDto.Language;
            }

            User.Jornada_Type = updateDto.Jornada_Type;
            User.Jornada_Start_Week = updateDto.Jornada_Start_Week ?? User.Jornada_Start_Week;
            User.Jornada_End_Week = updateDto.Jornada_End_Week ?? User.Jornada_End_Week;
            User.JornadaLaboralId = updateDto.JornadaLaboralId;
            User.LunesHoras = updateDto.LunesHoras ?? User.LunesHoras;
            User.MartesHoras = updateDto.MartesHoras ?? User.MartesHoras;
            User.MiercolesHoras = updateDto.MiercolesHoras ?? User.MiercolesHoras;
            User.JuevesHoras = updateDto.JuevesHoras ?? User.JuevesHoras;
            User.ViernesHoras = updateDto.ViernesHoras ?? User.ViernesHoras;
            User.SabadoHoras = updateDto.SabadoHoras ?? User.SabadoHoras;
            User.DomingoHoras = updateDto.DomingoHoras ?? User.DomingoHoras;

            // Agrega aquí cualquier otro campo

            try
            {
                await _db.SaveChangesAsync();
            }
            catch (DbUpdateException ex)
            {
                return StatusCode(500, new { message = "Error al actualizar el usuario", error = ex.Message });
            }

            return Ok(User);
        }

        [HttpGet("{id}/AnnualHours")]
        public async Task<IActionResult> GetAnnualHours(int id)
        {
            var hours = await _db.UserAnnualHours
                .Where(h => h.UserId == id)
                .OrderByDescending(h => h.Year)
                .Select(h => new { h.Id, h.Year, h.TotalHours })
                .ToListAsync();
            return Ok(hours);
        }

        [HttpPost("{id}/AnnualHours")]
        public async Task<IActionResult> SetAnnualHours(int id, [FromBody] UserAnnualHoursDto dto)
        {
            var record = await _db.UserAnnualHours.FirstOrDefaultAsync(h => h.UserId == id && h.Year == dto.Year);
            if (record == null)
            {
                record = new UserAnnualHours
                {
                    UserId = id,
                    Year = dto.Year,
                    TotalHours = dto.TotalHours
                };
                _db.UserAnnualHours.Add(record);
            }
            else
            {
                record.TotalHours = dto.TotalHours;
            }

            await _db.SaveChangesAsync();
            return Ok(record);
        }

        [HttpDelete("{id}/AnnualHours/{year}")]
        public async Task<IActionResult> DeleteAnnualHours(int id, int year)
        {
            var record = await _db.UserAnnualHours.FirstOrDefaultAsync(h => h.UserId == id && h.Year == year);
            if (record != null)
            {
                _db.UserAnnualHours.Remove(record);
                await _db.SaveChangesAsync();
            }
            return Ok(new { message = "Registro eliminado" });
        }

        // POST: api/Usuario/NewUsuario
        [HttpPost("NewUsuario")]
        public async Task<IActionResult> NewUsuario([FromBody] NewUsuarioDto dto)
        {
            if (string.IsNullOrWhiteSpace(dto.Username) || string.IsNullOrWhiteSpace(dto.Email) || string.IsNullOrWhiteSpace(dto.Password))
            {
                return BadRequest(new { message = "Datos obligatorios faltantes" });
            }

            var existe = await _db.Users.AnyAsync(u => u.Email.ToLower() == dto.Email.ToLower());
            if (existe)
            {
                return Conflict(new { message = "El usuario ya existe." });
            }

            var newUser = new User
            {
                Username = dto.Username,
                Email = dto.Email,
                Role = dto.Role ?? "USER",
                EmpresaId = dto.IdEmpresa,
                Date_Created = DateTime.Now,
                IsNotActive = dto.IsNotActive,
                Jornada_Type = dto.Jornada_Type,
                Jornada_Start_Week = dto.Jornada_Start_Week ?? 1,
                Jornada_End_Week = dto.Jornada_End_Week ?? 5,
                JornadaLaboralId = dto.JornadaLaboralId,
                LunesHoras = dto.LunesHoras ?? 0,
                MartesHoras = dto.MartesHoras ?? 0,
                MiercolesHoras = dto.MiercolesHoras ?? 0,
                JuevesHoras = dto.JuevesHoras ?? 0,
                ViernesHoras = dto.ViernesHoras ?? 0,
                SabadoHoras = dto.SabadoHoras ?? 0,
                DomingoHoras = dto.DomingoHoras ?? 0
            };

            // Hashear contraseña
            newUser.PasswordHash = _passwordHasher.HashPassword(newUser, dto.Password);

            // Hashear PIN si existe
            if (!string.IsNullOrEmpty(dto.Pin))
            {
                newUser.Pin = _passwordHasher.HashPassword(newUser, dto.Pin);
            }

            // Establecer idioma: DTO o Empresa
            if (!string.IsNullOrEmpty(dto.Language))
            {
                newUser.Language = dto.Language;
            }
            else
            {
                var empresa = await _db.Empresa.FindAsync(dto.IdEmpresa);
                if (empresa != null)
                {
                    newUser.Language = empresa.Language;
                }
            }

            _db.Users.Add(newUser);
            await _db.SaveChangesAsync();

            return Ok(new { message = "Usuario creado correctamente.", user = newUser });
        }
    }


}
