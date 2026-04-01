namespace WebApiAuth.Dtos
{
    public class NewUsuarioDto
    {
        public required string Username { get; set; }
        public required string Email { get; set; }
        public required string Password { get; set; }
        public string? Role { get; set; }
        public int IdEmpresa { get; set; }
        public string? Pin { get; set; }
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
