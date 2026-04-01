using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using System.Text;
using WebApiAuth.Data;
using WebApiAuth.Services;
using static System.Runtime.InteropServices.JavaScript.JSType;

var builder = WebApplication.CreateBuilder(args);
var configuration = builder.Configuration;

// Configurar DbContext
var connectionString = configuration.GetConnectionString("DefaultConnection");
builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseMySql(connectionString, new MySqlServerVersion(new Version(8, 0, 0))));

// Servicios
builder.Services.AddScoped<JwtService>();
builder.Services.AddScoped<Microsoft.AspNetCore.Identity.IPasswordHasher<WebApiAuth.Models.User>, Microsoft.AspNetCore.Identity.PasswordHasher<WebApiAuth.Models.User>>();
// También mantenemos el registro de la clase por si AuthController lo usa directamente
builder.Services.AddScoped<Microsoft.AspNetCore.Identity.PasswordHasher<WebApiAuth.Models.User>>();

// Agrega la política de CORS
builder.Services.AddCors(options =>
{
    options.AddPolicy("AllowVueApp",
        policy =>
        {
            policy.AllowAnyOrigin() //.WithOrigins("http://192.168.1.54:3000") // tu frontend en Vue
                  .AllowAnyHeader()
                  .AllowAnyMethod();
        });
});

builder.Services.AddControllers();

// Swagger/OpenApi
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

// JWT Authentication
var jwtSettings = configuration.GetSection("JwtSettings");
var secret = jwtSettings["Secret"] ?? "";
var key = Encoding.UTF8.GetBytes(secret);

builder.Services.AddAuthentication(options =>
{
    options.DefaultAuthenticateScheme = JwtBearerDefaults.AuthenticationScheme;
    options.DefaultChallengeScheme = JwtBearerDefaults.AuthenticationScheme;
})
.AddJwtBearer(options =>
{
    options.RequireHttpsMetadata = true; // activado para HTTPS
    options.SaveToken = true;
    options.TokenValidationParameters = new TokenValidationParameters
    {
        ValidateIssuerSigningKey = true,
        IssuerSigningKey = new SymmetricSecurityKey(key),
        ValidateIssuer = true,
        ValidIssuer = jwtSettings["Issuer"],
        ValidateAudience = true,
        ValidAudience = jwtSettings["Audience"],
        ValidateLifetime = true,
        ClockSkew = TimeSpan.Zero
    };
});

builder.Services.AddAuthorization();

var app = builder.Build();

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();

}
app.UseCors("AllowVueApp");
app.UseRouting();
app.UseAuthentication();
app.UseAuthorization();

app.MapControllers();

// >>> TEMPORARY DB FIX START <<<
using (var scope = app.Services.CreateScope())
{
    var context = scope.ServiceProvider.GetRequiredService<AppDbContext>();
    try {
        Console.WriteLine("Aplicando migraciones si es necesario...");
        context.Database.Migrate();
        Console.WriteLine("Verificando estructura de base de datos...");
        
        var tablesToUpdate = new Dictionary<string, List<(string Name, string Type)>> {
            { "REGISTROS", new List<(string, string)> { ("IsNotUpdated", "TINYINT(1) NOT NULL DEFAULT 0") } },
            { "USERS", new List<(string, string)> { ("IsNotActive", "TINYINT(1) NOT NULL DEFAULT 0"), ("Language", "VARCHAR(10) NOT NULL DEFAULT 'es'") } }
        };

        foreach (var table in tablesToUpdate) {
            foreach (var col in table.Value) {
                try {
                    context.Database.ExecuteSqlRaw($"ALTER TABLE `{table.Key}` ADD `{col.Name}` {col.Type};");
                    Console.WriteLine($"Columna '{col.Name}' añadida con éxito a '{table.Key}'.");
                } catch (Exception ex) {
                    if (ex.Message.Contains("Duplicate column name", StringComparison.OrdinalIgnoreCase)) {
                        Console.WriteLine($"La columna '{col.Name}' ya existe en '{table.Key}'.");
                    } else {
                        Console.WriteLine($"Error al añadir '{col.Name}' a '{table.Key}': {ex.Message}");
                    }
                }
            }
        }
        Console.WriteLine("¡Verificación de estructura finalizada!");
    } catch (Exception ex) {
        Console.WriteLine($"Error general en el fix de DB: {ex.Message}");
    }
}
// >>> TEMPORARY DB FIX END <<<

app.Run();
