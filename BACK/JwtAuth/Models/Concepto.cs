using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("TEMPHORA_CONCEPTS")]
    public class Concepto
    {
        [Key]
        public int Id { get; set; }

        [Required]
        [MaxLength(100)]
        public string Nombre { get; set; } = null!;

        public double Horas { get; set; }

        [Required]
        [MaxLength(20)]
        public string Color { get; set; } = "#3b82f6"; // Color hexadecimal por defecto

        public int EmpresaId { get; set; }
    }
}
