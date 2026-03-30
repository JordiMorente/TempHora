using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("USERS")]
    public class User
    {
        [Key]
        public int Id { get; set; }

        [Required]
        [MaxLength(100)]
        public string Username { get; set; } = null!;

        [Required]
        [MaxLength(200)]
        public string Email { get; set; } = null!;

        [Required]
        public string PasswordHash { get; set; } = null!; // usar PasswordHasher

        [Required]
        public DateTime Date_Created { get; set; } = DateTime.Now!; // usar PasswordHasher

        [MaxLength(50)]
        public string? Role { get; set; }

        public int EmpresaId { get; set; }
        public Empresa? Empresa { get; set; }

        [MaxLength(255)]
        public string? BiometricToken { get; set; }

        public string? Pin { get; set; }
        public bool IsNotActive { get; set; } = false;

        [MaxLength(10)]
        public string Language { get; set; } = "es";
    }
}
