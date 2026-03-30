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
    }
}
