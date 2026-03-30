namespace WebApiAuth.Dtos
{
    public class LaborDayDto
    {
        public DateTime Date { get; set; }
        public string Type { get; set; } = null!; // "Festivo" o "Laborable"
        public int EmpresaId { get; set; }
    }

    public class VacationDayDto
    {
        public DateTime Date { get; set; }
        public int UsuarioId { get; set; }
        public int EmpresaId { get; set; }
    }

    public class VacationRequestDto
    {
        public int Id { get; set; }
        public DateTime Date { get; set; }
        public int UsuarioId { get; set; }
        public string Status { get; set; } = "PENDING";
        public string? Username { get; set; }
    }
}
