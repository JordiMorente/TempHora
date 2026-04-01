using System.Collections.Generic;

namespace WebApiAuth.Dtos
{
    public class AuthResponse
    {
        public string Token { get; set; } = null!;
        public int UserId { get; set; }
        public string Username { get; set; } = null!;
        public string EmpresaID { get; set; } = null!;
        public string EmpresaName { get; set; } = null!;
        public string Role { get; set; } = null!;
        public string Language { get; set; } = "es";

        // Horas Directas del Usuario
        public decimal LunesHoras { get; set; }
        public decimal MartesHoras { get; set; }
        public decimal MiercolesHoras { get; set; }
        public decimal JuevesHoras { get; set; }
        public decimal ViernesHoras { get; set; }
        public decimal SabadoHoras { get; set; }
        public decimal DomingoHoras { get; set; }

        // Horas de la Jornada Laboral (Template)
        public List<JornadaLaboralMesDto>? JornadaDetalles { get; set; }
        public List<JornadaLaboralExcepcionDto>? JornadaExcepciones { get; set; }
    }

}
