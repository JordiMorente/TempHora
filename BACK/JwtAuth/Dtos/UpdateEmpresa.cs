namespace WebApiAuth.Dtos
{
    public class UpdateEmpresaDto
    {
       public required string Name { get; set; }
       public string Language { get; set; } = "es";
    }
}
