namespace WebApiAuth.Dtos
{
    public class NewEmpresaDto
    {
        public required string Name { get; set; }
        public string Language { get; set; } = "es";
    }

}
