using System;
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace WebApiAuth.Models
{
    [Table("LOGIN_LOGS")]
    public class LoginLog
    {
        [Key]
        public int Id { get; set; }

        public int EmpresaId { get; set; }
        public string? EmpresaName { get; set; }

        public int UserId { get; set; }
        public string? UserName { get; set; }

        public string? Role { get; set; }

        public DateTime FechaHora { get; set; }

        public string? Latitud { get; set; }
        public string? Longitud { get; set; }

        public string? IpPublica { get; set; }
    }
}
