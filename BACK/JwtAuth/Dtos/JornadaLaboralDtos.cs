namespace WebApiAuth.Dtos
{
    public class JornadaLaboralMesDto
    {
        public int Mes { get; set; }
        public decimal LunesHoras { get; set; }
        public decimal MartesHoras { get; set; }
        public decimal MiercolesHoras { get; set; }
        public decimal JuevesHoras { get; set; }
        public decimal ViernesHoras { get; set; }
        public decimal SabadoHoras { get; set; }
        public decimal DomingoHoras { get; set; }
    }

    public class JornadaLaboralExcepcionDto
    {
        public int Id { get; set; }
        public DateTime Fecha { get; set; }
        public double Horas { get; set; }
        public string? Motivo { get; set; }
    }

    public class JornadaLaboralDto
    {
        public int Id { get; set; }
        public string Nombre { get; set; } = null!;
        public int EmpresaId { get; set; }
        public List<JornadaLaboralMesDto>? Detalles { get; set; }
        public List<JornadaLaboralExcepcionDto>? Excepciones { get; set; }
    }

    public class NewJornadaLaboralDto
    {
        public string Nombre { get; set; } = null!;
        public int EmpresaId { get; set; }
        public List<JornadaLaboralMesDto>? Detalles { get; set; }
        public List<JornadaLaboralExcepcionDto>? Excepciones { get; set; }
    }
}
