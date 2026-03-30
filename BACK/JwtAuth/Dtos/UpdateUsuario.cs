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
    }
}
