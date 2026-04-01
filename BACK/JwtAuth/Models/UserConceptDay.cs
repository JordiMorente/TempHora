using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("TEMPHORA_USER_CONCEPTS")]
    public class UserConceptDay
    {
        [Key]
        public int Id { get; set; }

        public int ConceptoId { get; set; }
        public virtual Concepto? Concepto { get; set; }

        public int UsuarioId { get; set; }

        [Required]
        public DateTime Date { get; set; }
    }
}
