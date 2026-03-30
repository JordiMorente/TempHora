namespace WebApiAuth.Dtos
{
    public class BiometricLoginRequest
    {
        public string Email { get; set; } = null!;
        public string BiometricToken { get; set; } = null!;
        public string? Latitud { get; set; }
        public string? Longitud { get; set; }
        public string? IpPublica { get; set; }
    }
}
