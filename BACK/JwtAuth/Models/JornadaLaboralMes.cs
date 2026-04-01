using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("JORNADAS_LABORALES_MES")]
    public class JornadaLaboralMes
    {
        [Key]
        public int Id { get; set; }

        public int JornadaLaboralId { get; set; }
        public int Mes { get; set; } // 1-12

        [Column(TypeName = "decimal(18,2)")]
        public decimal LunesHoras { get; set; } = 0;
        [Column(TypeName = "decimal(18,2)")]
        public decimal MartesHoras { get; set; } = 0;
        [Column(TypeName = "decimal(18,2)")]
        public decimal MiercolesHoras { get; set; } = 0;
        [Column(TypeName = "decimal(18,2)")]
        public decimal JuevesHoras { get; set; } = 0;
        [Column(TypeName = "decimal(18,2)")]
        public decimal ViernesHoras { get; set; } = 0;
        [Column(TypeName = "decimal(18,2)")]
        public decimal SabadoHoras { get; set; } = 0;
        [Column(TypeName = "decimal(18,2)")]
        public decimal DomingoHoras { get; set; } = 0;
    }
}
