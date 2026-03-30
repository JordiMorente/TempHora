using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using WebApiAuth.Data;
using WebApiAuth.Models;

namespace WebApiAuth.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class MotivosController : ControllerBase
    {
        private readonly AppDbContext _context;

        public MotivosController(AppDbContext context)
        {
            _context = context;
        }

        [HttpGet]
        public async Task<ActionResult<IEnumerable<object>>> GetMotivos(string lang = "es")
        {
            var motivos = await _context.Motivos.ToListAsync();
            
            return motivos.Select(m => new
            {
                m.Id,
                m.Codigo,
                Texto = GetTextoPorIdioma(m, lang)
            }).ToList();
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
}
