using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using WebApiAuth.Data;
using System;
using System.Linq;
using System.Threading.Tasks;

namespace WebApiAuth.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    [Authorize]
    public class DashboardController : ControllerBase
    {
        private readonly AppDbContext _context;

        public DashboardController(AppDbContext context)
        {
            _context = context;
        }

        [HttpGet("Summary")]
        public async Task<IActionResult> GetSummary([FromQuery] int? empresaIdFiltro = null)
        {
            var userRole = User.Claims.FirstOrDefault(c => c.Type == System.Security.Claims.ClaimTypes.Role)?.Value;
            var empresaIdClaim = User.Claims.FirstOrDefault(c => c.Type == "EmpresaId")?.Value;
            int? jwtEmpresaId = string.IsNullOrEmpty(empresaIdClaim) ? null : int.Parse(empresaIdClaim);

            if (userRole != "SUPER" && userRole != "ADMIN") return Forbid();

            // Identificar empresa objetivo
            int? targetEmpresaId = null;
            if (userRole == "ADMIN") 
            {
                targetEmpresaId = jwtEmpresaId;
            }
            else if (userRole == "SUPER" && empresaIdFiltro.HasValue && empresaIdFiltro > 0) 
            {
                targetEmpresaId = empresaIdFiltro;
            }

            // Filtramos según rol (Total de empresas siempre sistémico si es SUPER)
            int totalCompanies = await _context.Empresa.CountAsync();
            if (userRole == "ADMIN") totalCompanies = 1;

            var usersQuery = _context.Users.Where(u => !u.IsNotActive);
            if (targetEmpresaId.HasValue) 
                usersQuery = usersQuery.Where(u => u.EmpresaId == targetEmpresaId.Value);
            var totalUsers = await usersQuery.CountAsync();
            
            // Día actual en España (CET/CEST)
            var timezone = TimeZoneInfo.FindSystemTimeZoneById("Central European Standard Time");
            var spainNow = TimeZoneInfo.ConvertTimeFromUtc(DateTime.UtcNow, timezone);
            var todayStartUtc = TimeZoneInfo.ConvertTimeToUtc(spainNow.Date, timezone);
            var todayEndUtc = todayStartUtc.AddDays(1);

            var registrosQuery = _context.Registros.Where(r => r.FechaHoraModificada >= todayStartUtc && r.FechaHoraModificada < todayEndUtc);
            if (targetEmpresaId.HasValue)
                registrosQuery = registrosQuery.Where(r => r.EmpresaId == targetEmpresaId.Value);

            var totalRegistersToday = await registrosQuery.CountAsync();

            // Usuarios "activos" (último evento es entrada hoy)
            var activeUsersRaw = await registrosQuery
                .GroupBy(r => r.UsuarioId)
                .Select(g => g.OrderByDescending(r => r.FechaHoraModificada).Select(r => r.Tipo).FirstOrDefault())
                .ToListAsync();

            var activeUsersCount = activeUsersRaw.Count(t => t != null && t.ToLower() == "entrada");

            return Ok(new
            {
                TotalCompanies = totalCompanies,
                TotalUsers = totalUsers,
                TotalRegistersToday = totalRegistersToday,
                ActiveUsersCount = activeUsersCount
            });
        }
    }
}
