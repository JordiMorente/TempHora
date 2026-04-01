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
    public class ConceptoController : ControllerBase
    {
        private readonly AppDbContext _db;

        public ConceptoController(AppDbContext db)
        {
            _db = db;
        }

        [HttpGet("{empresaId}")]
        public async Task<IActionResult> GetByEmpresa(int empresaId)
        {
            var conceptos = await _db.Conceptos
                .Where(c => c.EmpresaId == empresaId)
                .Select(c => new ConceptoDto
                {
                    Id = c.Id,
                    Nombre = c.Nombre,
                    Horas = c.Horas,
                    Color = c.Color,
                    EmpresaId = c.EmpresaId
                })
                .ToListAsync();
            return Ok(conceptos);
        }

        [HttpPost]
        [Authorize(Roles = "ADMIN,SUPER")]
        public async Task<IActionResult> Create([FromBody] ConceptoDto dto)
        {
            var concepto = new Concepto
            {
                Nombre = dto.Nombre,
                Horas = dto.Horas,
                Color = dto.Color,
                EmpresaId = dto.EmpresaId
            };
            _db.Conceptos.Add(concepto);
            await _db.SaveChangesAsync();
            return Ok(new { message = "Concepto creado", id = concepto.Id });
        }

        [HttpPut("{id}")]
        [Authorize(Roles = "ADMIN,SUPER")]
        public async Task<IActionResult> Update(int id, [FromBody] ConceptoDto dto)
        {
            var concepto = await _db.Conceptos.FindAsync(id);
            if (concepto == null) return NotFound();

            concepto.Nombre = dto.Nombre;
            concepto.Horas = dto.Horas;
            concepto.Color = dto.Color;

            await _db.SaveChangesAsync();
            return Ok(new { message = "Concepto actualizado" });
        }

        [HttpDelete("{id}")]
        [Authorize(Roles = "ADMIN,SUPER")]
        public async Task<IActionResult> Delete(int id)
        {
            var concepto = await _db.Conceptos.FindAsync(id);
            if (concepto == null) return NotFound();

            // Eliminar marcaciones vinculadas
            var marcaciones = _db.UserConcepts.Where(u => u.ConceptoId == id);
            _db.UserConcepts.RemoveRange(marcaciones);

            _db.Conceptos.Remove(concepto);
            await _db.SaveChangesAsync();
            return Ok(new { message = "Concepto eliminado" });
        }
    }
}
