using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("EMPRESA")]
    public class Empresa
    {
        [Key]
        public int Id { get; set; }

        [Required]
        [MaxLength(200)]
        public required string Name { get; set; }

        [MaxLength(10)]
        public string Language { get; set; } = "es";

        public ICollection<User>? Users { get; set; }
    }
}
