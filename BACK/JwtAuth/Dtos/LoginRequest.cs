namespace WebApiAuth.Dtos
{
    public class LoginRequest
    {

        public string? Email { get; set; }
        public string? Password { get; set; }
        public string? Pin { get; set; }
        public string? Latitud { get; set; }
        public string? Longitud { get; set; }
        public string? IpPublica { get; set; }
    }
}
