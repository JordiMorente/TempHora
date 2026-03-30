using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("TEMPHORA_LABOR_DAYS")]
    public class LaborDay
    {
        [Key]
        public int Id { get; set; }

        [Required]
        public DateTime Date { get; set; }

        [Required]
        [MaxLength(20)]
        public string Type { get; set; } = null!; // "Festivo" o "Laborable"

        public int EmpresaId { get; set; }
    }
}
