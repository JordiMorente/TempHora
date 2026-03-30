namespace WebApiAuth.Dtos
{
    public class AuthResponse
    {
        public string Token { get; set; } = null!;
        public int UserId { get; set; }
        public string Username { get; set; } = null!;
        public string EmpresaID { get; set; } = null!;
        public string EmpresaName { get; set; } = null!;
        public string Role { get; set; } = null!;
        public string Language { get; set; } = "es";
    }
}
