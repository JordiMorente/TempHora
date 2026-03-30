using System;

namespace WebApiAuth.Dtos
{
    public class RegistroRequestDto
    {
        public int EmpresaId { get; set; }
        public int UsuarioId { get; set; }
        public string Tipo { get; set; } = null!; // entrada o salida
        public DateTime FechaHora { get; set; }
        public string? Latitud { get; set; }
        public string? Longitud { get; set; }
        public int? MotivoId { get; set; }
    }
}
