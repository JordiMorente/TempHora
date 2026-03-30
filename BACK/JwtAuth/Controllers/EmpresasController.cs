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
    public class EmpresaController : ControllerBase
    {
        private readonly AppDbContext _db;

        public EmpresaController(AppDbContext db)
        {
            _db = db;
        }

        [HttpGet]
        public async Task<ActionResult<IEnumerable<Empresa>>> GetEmpresas()
        {
            var empresa = await _db.Empresa.ToListAsync();
            return Ok(empresa);
        }

        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateEmpresa(int id, [FromBody] UpdateEmpresaDto updateDto)
        {
            // Buscar la empresa por ID
            var empresa = await _db.Empresa.FindAsync(id);

            if (empresa == null)
                return NotFound(new { message = "Empresa no encontrada" });

            // Actualizar campos
            empresa.Name = updateDto.Name;
            empresa.Language = updateDto.Language;

            // Agrega aquí cualquier otro campo

            try
            {
                await _db.SaveChangesAsync();
            }
            catch (DbUpdateException ex)
            {
                return StatusCode(500, new { message = "Error al actualizar la empresa", error = ex.Message });
            }

            return Ok(empresa);
        }

        // POST: api/Empresas/NewEmpresa
        [HttpPost("NewEmpresa")]
        public async Task<IActionResult> NewEmpresa([FromBody] NewEmpresaDto dto)
        {
            if (string.IsNullOrWhiteSpace(dto.Name))
            {
                return BadRequest(new { message = "El nombre de la empresa es obligatorio." });
            }

            // Verificar si la empresa ya existe (case-insensitive)
            var existe = await _db.Empresa
                .AnyAsync(e => e.Name.ToLower() == dto.Name.ToLower());

            if (existe)
            {
                return Conflict(new { message = "La empresa ya existe." });
            }

            // Crear nueva empresa
            var nuevaEmpresa = new Empresa
            {
                Name = dto.Name,
                Language = dto.Language
            };

            _db.Empresa.Add(nuevaEmpresa);
            await _db.SaveChangesAsync();

            return Ok(new { message = "Empresa creada correctamente.", empresa = nuevaEmpresa });
        }
    }


}
