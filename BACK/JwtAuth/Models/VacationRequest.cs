using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("TEMPHORA_VACATION_REQUESTS")]
    public class VacationRequest
    {
        [Key]
        public int Id { get; set; }

        [Required]
        public DateTime Date { get; set; }

        [Required]
        public int UsuarioId { get; set; }

        [Required]
        [MaxLength(20)]
        public string Status { get; set; } = "PENDING"; // "PENDING", "APPROVED", "REJECTED"

        public DateTime DateRequested { get; set; } = DateTime.Now;

        [ForeignKey("UsuarioId")]
        public User? Usuario { get; set; }
    }
}
