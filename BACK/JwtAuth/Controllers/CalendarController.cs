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
    public class CalendarController : ControllerBase
    {
        private readonly AppDbContext _db;

        public CalendarController(AppDbContext db)
        {
            _db = db;
        }

        private string? GetUserRole() => User.FindFirst(ClaimTypes.Role)?.Value;

        [HttpGet("LaborDays/{empresaId}/{year}")]
        public async Task<IActionResult> GetLaborDays(int empresaId, int year)
        {
            var days = await _db.LaborDays
                .Where(d => d.EmpresaId == empresaId && d.Date.Year == year)
                .ToListAsync();
            return Ok(days);
        }

        [HttpPost("LaborDay")]
        public async Task<IActionResult> ToggleLaborDay([FromBody] LaborDayDto dto)
        {
            var role = GetUserRole();
            if (role != "ADMIN" && role != "SUPER")
            {
                return Forbid();
            }

            var day = await _db.LaborDays
                .FirstOrDefaultAsync(d => d.EmpresaId == dto.EmpresaId && d.Date.Date == dto.Date.Date);

            if (day == null)
            {
                day = new LaborDay
                {
                    Date = dto.Date.Date,
                    Type = dto.Type,
                    EmpresaId = dto.EmpresaId
                };
                _db.LaborDays.Add(day);
            }
            else
            {
                // Toggle logic: If same type is sent as already exists, delete it (clean)
                if (day.Type == dto.Type)
                {
                    _db.LaborDays.Remove(day);
                }
                else
                {
                    day.Type = dto.Type;
                }
            }

            await _db.SaveChangesAsync();
            return Ok(new { message = "Calendario laboral actualizado", type = day.Id == 0 ? "deleted" : "updated" });
        }

        [HttpGet("Vacations/{usuarioId}/{year}")]
        public async Task<IActionResult> GetVacations(int usuarioId, int year)
        {
            var days = await _db.Vacations
                .Where(d => d.UsuarioId == usuarioId && d.Date.Year == year)
                .ToListAsync();
            return Ok(days);
        }

        [HttpPost("Vacation")]
        public async Task<IActionResult> ToggleVacation([FromBody] VacationDayDto dto)
        {
            var role = GetUserRole();
            if (role != "ADMIN" && role != "SUPER")
            {
                // A user cannot set their own vacations in this logic? 
                // "si es USER solo debe mostrar". 
                // So only ADMIN/SUPER can edit vacations.
                return Forbid();
            }

            var day = await _db.Vacations
                .FirstOrDefaultAsync(d => d.UsuarioId == dto.UsuarioId && d.Date.Date == dto.Date.Date);

            if (day == null)
            {
                day = new VacationDay
                {
                    Date = dto.Date.Date,
                    UsuarioId = dto.UsuarioId
                };
                _db.Vacations.Add(day);
            }
            else
            {
                _db.Vacations.Remove(day);
            }

            await _db.SaveChangesAsync();
            return Ok(new { message = "Vacaciones actualizadas" });
        }
        // --- VACATION REQUESTS (Solicitudes de vacaciones) ---

        [HttpPost("RequestVacation")]
        public async Task<IActionResult> RequestVacation([FromBody] VacationRequestDto dto)
        {
            var userIdStr = User.FindFirst(ClaimTypes.NameIdentifier)?.Value;
            if (string.IsNullOrEmpty(userIdStr)) return Unauthorized();
            int currentUserId = int.Parse(userIdStr);

            // Solo el propio usuario puede solicitar sus vacaciones
            if (currentUserId != dto.UsuarioId) return Forbid();

            var request = new VacationRequest
            {
                Date = dto.Date.Date, // Usar solo la fecha para evitar desfases
                UsuarioId = dto.UsuarioId,
                Status = "PENDING"
            };

            // Toggle: Si ya existe una solicitud PENDIENTE para este día, la eliminamos
            var existing = await _db.VacationRequests
                .FirstOrDefaultAsync(r => r.UsuarioId == request.UsuarioId && r.Date == request.Date && r.Status == "PENDING");

            if (existing != null)
            {
                _db.VacationRequests.Remove(existing);
                await _db.SaveChangesAsync();
                return Ok(new { message = "Solicitud eliminada" });
            }

            _db.VacationRequests.Add(request);
            await _db.SaveChangesAsync();
            return Ok(new { message = "Solicitud creada" });
        }

        [HttpGet("PendingRequests/{empresaId}")]
        [Authorize(Roles = "ADMIN,SUPER")]
        public async Task<ActionResult<IEnumerable<VacationRequestDto>>> GetPendingRequests(int empresaId)
        {
            return await _db.VacationRequests
                .Include(r => r.Usuario)
                .Where(r => r.Usuario != null && r.Usuario.EmpresaId == empresaId && r.Status == "PENDING")
                .Select(r => new VacationRequestDto
                {
                    Id = r.Id,
                    Date = r.Date,
                    UsuarioId = r.UsuarioId,
                    Status = r.Status,
                    Username = r.Usuario!.Username
                })
                .ToListAsync();
        }

        [HttpPost("ApproveRequest/{id}")]
        [Authorize(Roles = "ADMIN,SUPER")]
        public async Task<IActionResult> ApproveRequest(int id)
        {
            var request = await _db.VacationRequests.FindAsync(id);
            if (request == null) return NotFound();

            request.Status = "APPROVED";

            // Guardar en la tabla final de vacaciones
            var vacation = new VacationDay
            {
                Date = request.Date,
                UsuarioId = request.UsuarioId
            };

            // Solo si no existe ya
            var exist = await _db.Vacations.AnyAsync(v => v.UsuarioId == vacation.UsuarioId && v.Date == vacation.Date);
            if (!exist)
            {
                _db.Vacations.Add(vacation);
            }

            await _db.SaveChangesAsync();
            return Ok();
        }

        [HttpPost("RejectRequest/{id}")]
        [Authorize(Roles = "ADMIN,SUPER")]
        public async Task<IActionResult> RejectRequest(int id)
        {
            var request = await _db.VacationRequests.FindAsync(id);
            if (request == null) return NotFound();

            request.Status = "REJECTED";
            await _db.SaveChangesAsync();
            return Ok();
        }

        [HttpGet("MyRequests/{usuarioId}")]
        public async Task<ActionResult<IEnumerable<VacationRequestDto>>> GetMyRequests(int usuarioId)
        {
            var userIdStr = User.FindFirst(System.Security.Claims.ClaimTypes.NameIdentifier)?.Value;
            if (string.IsNullOrEmpty(userIdStr) || int.Parse(userIdStr) != usuarioId) return Forbid();

            return await _db.VacationRequests
                .Where(r => r.UsuarioId == usuarioId && r.Status == "PENDING")
                .Select(r => new VacationRequestDto
                {
                    Id = r.Id,
                    Date = r.Date,
                    UsuarioId = r.UsuarioId,
                    Status = r.Status
                })
                .ToListAsync();
        }

        [HttpGet("NotificationCount/{empresaId}")]
        [Authorize(Roles = "ADMIN,SUPER")]
        public async Task<ActionResult<int>> GetNotificationCount(int empresaId)
        {
            return await _db.VacationRequests
                .Include(r => r.Usuario)
                .CountAsync(r => r.Usuario != null && r.Usuario.EmpresaId == empresaId && r.Status == "PENDING");
        }

        // --- CONCEPTO USER DAYS ---

        [HttpGet("UserConcepts/{usuarioId}/{year}")]
        public async Task<IActionResult> GetUserConcepts(int usuarioId, int year)
        {
            var days = await _db.UserConcepts
                .Include(d => d.Concepto)
                .Where(d => d.UsuarioId == usuarioId && d.Date.Year == year)
                .Select(d => new UserConceptDayDto
                {
                    Id = d.Id,
                    ConceptoId = d.ConceptoId,
                    UsuarioId = d.UsuarioId,
                    Date = d.Date,
                    ConceptoNombre = d.Concepto!.Nombre,
                    ConceptoColor = d.Concepto!.Color,
                    Horas = d.Concepto!.Horas
                })
                .ToListAsync();
            return Ok(days);
        }

        [HttpPost("UserConcept")]
        [Authorize(Roles = "ADMIN,SUPER")]
        public async Task<IActionResult> ToggleUserConcept([FromBody] UserConceptDayDto dto)
        {
            var day = await _db.UserConcepts
                .FirstOrDefaultAsync(d => d.UsuarioId == dto.UsuarioId && d.Date.Date == dto.Date.Date);

            if (day == null)
            {
                if (dto.ConceptoId > 0)
                {
                    day = new UserConceptDay
                    {
                        Date = dto.Date.Date,
                        UsuarioId = dto.UsuarioId,
                        ConceptoId = dto.ConceptoId
                    };
                    _db.UserConcepts.Add(day);
                }
            }
            else
            {
                if (dto.ConceptoId == 0)
                {
                    _db.UserConcepts.Remove(day);
                }
                else
                {
                    day.ConceptoId = dto.ConceptoId;
                }
            }

            await _db.SaveChangesAsync();
            return Ok(new { message = "Calendario actualizado" });
        }
    }
}
