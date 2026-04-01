using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;
using System.Text.Json.Serialization;

namespace WebApiAuth.Models
{
    [Table("JORNADAS_LABORALES")]
    public class JornadaLaboral
    {
        [Key]
        public int Id { get; set; }

        [Required]
        [MaxLength(100)]
        public string Nombre { get; set; } = null!;

        public int EmpresaId { get; set; }
        
        [JsonIgnore]
        public Empresa? Empresa { get; set; }

        public ICollection<JornadaLaboralMes> Detalles { get; set; } = new List<JornadaLaboralMes>();
        public ICollection<JornadaLaboralExcepcion> Excepciones { get; set; } = new List<JornadaLaboralExcepcion>();
    }
}
