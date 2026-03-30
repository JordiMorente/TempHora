using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("MOTIVOS")]
    public class Motivo
    {
        [Key]
        public int Id { get; set; }

        [Required]
        [MaxLength(20)]
        public string Codigo { get; set; } = null!; // INICIO, FINAL, MEDICO, OTROS

        [Required]
        [MaxLength(100)]
        public string Texto_ES { get; set; } = null!;

        [Required]
        [MaxLength(100)]
        public string Texto_CA { get; set; } = null!;

        [Required]
        [MaxLength(100)]
        public string Texto_EN { get; set; } = null!;

        [Required]
        [MaxLength(100)]
        public string Texto_EU { get; set; } = null!;

        [Required]
        [MaxLength(100)]
        public string Texto_GL { get; set; } = null!;

        [Required]
        [MaxLength(100)]
        public string Texto_FR { get; set; } = null!;

        [Required]
        [MaxLength(100)]
        public string Texto_IT { get; set; } = null!;
    }
}
