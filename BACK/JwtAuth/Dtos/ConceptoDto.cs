namespace WebApiAuth.Dtos
{
    public class ConceptoDto
    {
        public int Id { get; set; }
        public string Nombre { get; set; } = null!;
        public double Horas { get; set; }
        public string Color { get; set; } = "#3b82f6";
        public int EmpresaId { get; set; }
    }

    public class UserConceptDayDto
    {
        public int Id { get; set; }
        public int ConceptoId { get; set; }
        public int UsuarioId { get; set; }
        public DateTime Date { get; set; }
        public string? ConceptoNombre { get; set; }
        public string? ConceptoColor { get; set; }
        public double Horas { get; set; }
    }
}
