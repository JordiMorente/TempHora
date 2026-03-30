using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("USER_ANNUAL_HOURS")]
    public class UserAnnualHours
    {
        [Key]
        public int Id { get; set; }

        [Required]
        public int UserId { get; set; }

        [Required]
        public int Year { get; set; }

        [Required]
        [Column(TypeName = "decimal(18,2)")]
        public decimal TotalHours { get; set; }

        [ForeignKey("UserId")]
        public User? User { get; set; }
    }
}
