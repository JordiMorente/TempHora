using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("REGISTROS")]
    public class Registro
    {
        [Key]
        public int Id { get; set; }

        [Required]
        [MaxLength(20)]
        public string Tipo { get; set; } = null!; // entrada/salida

        [Required]
        public DateTime FechaHoraOriginal { get; set; }

        [Required]
        public DateTime FechaHoraModificada { get; set; }

        [MaxLength(50)]
        public string? LatitudOriginal { get; set; }

        [MaxLength(50)]
        public string? LongitudOriginal { get; set; }

        [MaxLength(50)]
        public string? LatitudModificada { get; set; }

        [MaxLength(50)]
        public string? LongitudModificada { get; set; }

        public int EmpresaId { get; set; }

        [ForeignKey("EmpresaId")]
        public Empresa? Empresa { get; set; }

        public int UsuarioId { get; set; }
        
        [ForeignKey("UsuarioId")]
        public User? Usuario { get; set; }

        public int? MotivoId { get; set; }

        [ForeignKey("MotivoId")]
        public Motivo? Motivo { get; set; }

        public bool IsNotUpdated { get; set; } = false;
    }
}
