using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;
using System.Text.Json.Serialization;

namespace WebApiAuth.Models
{
    [Table("JORNADAS_LABORALES_EXCEPCIONES")]
    public class JornadaLaboralExcepcion
    {
        [Key]
        public int Id { get; set; }

        public int JornadaLaboralId { get; set; }
        [JsonIgnore]
        public JornadaLaboral? JornadaLaboral { get; set; }

        [Required]
        public DateTime Fecha { get; set; }

        public double Horas { get; set; }

        [MaxLength(255)]
        public string? Motivo { get; set; }
    }
}
