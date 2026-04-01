using System.ComponentModel.DataAnnotations;

namespace WebApiAuth.Dtos
{
    public class UpdateUsuarioDto
    {
        public required string Username { get; set; }
        public string Email { get; set; } = null!;
        public string? Role { get; set; }
        public string? Pin { get; set; }
        public string? Password { get; set; }
        public bool IsNotActive { get; set; }
        public string? Language { get; set; }
        public string? Jornada_Type { get; set; }
        public int? Jornada_Start_Week { get; set; }
        public int? Jornada_End_Week { get; set; }
        public int? JornadaLaboralId { get; set; }
        public decimal? LunesHoras { get; set; }
        public decimal? MartesHoras { get; set; }
        public decimal? MiercolesHoras { get; set; }
        public decimal? JuevesHoras { get; set; }
        public decimal? ViernesHoras { get; set; }
        public decimal? SabadoHoras { get; set; }
        public decimal? DomingoHoras { get; set; }
    }
}
