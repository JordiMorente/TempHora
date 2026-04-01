using Microsoft.EntityFrameworkCore;
using WebApiAuth.Models;

namespace WebApiAuth.Data
{
    public class AppDbContext : DbContext
    {
        public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

        public DbSet<User> Users { get; set; } = null!;
        public DbSet<Empresa> Empresa { get; set; } = null!;
        public DbSet<Registro> Registros { get; set; } = null!;
        public DbSet<Motivo> Motivos { get; set; } = null!;
        public DbSet<UserAnnualHours> UserAnnualHours { get; set; } = null!;
        public DbSet<LoginLog> LoginLogs { get; set; } = null!;
        public DbSet<LaborDay> LaborDays { get; set; } = null!;
        public DbSet<VacationDay> Vacations { get; set; } = null!;
        public DbSet<VacationRequest> VacationRequests { get; set; } = null!;
        public DbSet<JornadaLaboral> JornadasLaborales { get; set; } = null!;
        public DbSet<JornadaLaboralMes> JornadasLaboralesMeses { get; set; } = null!;
        public DbSet<JornadaLaboralExcepcion> JornadaLaboralExcepciones { get; set; } = null!;
        public DbSet<Concepto> Conceptos { get; set; } = null!;
        public DbSet<UserConceptDay> UserConcepts { get; set; } = null!;

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            base.OnModelCreating(modelBuilder);

            modelBuilder.Entity<User>(b =>
            {
                b.HasIndex(u => u.Email).IsUnique();
                b.HasIndex(u => u.Pin).IsUnique();
            });

            modelBuilder.Entity<JornadaLaboral>()
                .HasMany(j => j.Detalles)
                .WithOne()
                .HasForeignKey(d => d.JornadaLaboralId)
                .OnDelete(DeleteBehavior.Cascade);

            modelBuilder.Entity<JornadaLaboral>()
                .HasMany(j => j.Excepciones)
                .WithOne(e => e.JornadaLaboral)
                .HasForeignKey(e => e.JornadaLaboralId)
                .OnDelete(DeleteBehavior.Cascade);

            modelBuilder.Entity<User>()
                .HasOne(u => u.JornadaLaboral)
                .WithMany()
                .HasForeignKey(u => u.JornadaLaboralId)
                .OnDelete(DeleteBehavior.SetNull);

            modelBuilder.Entity<User>()
                    .HasOne(u => u.Empresa)
                    .WithMany(e => e.Users)
                    .HasForeignKey(u => u.EmpresaId)
                    .OnDelete(DeleteBehavior.Restrict);

            modelBuilder.Entity<Motivo>().HasData(
                new Motivo { Id = 1, Codigo = "INICIO", Texto_ES = "Inicio jornada", Texto_CA = "Inici jornada", Texto_EN = "Start shift", Texto_EU = "Junaldi hasiera", Texto_GL = "Inicio xornada", Texto_FR = "Début de journée", Texto_IT = "Inizio giornata" },
                new Motivo { Id = 2, Codigo = "FINAL", Texto_ES = "Final jornada", Texto_CA = "Final jornada", Texto_EN = "End shift", Texto_EU = "Junaldi amaiera", Texto_GL = "Final xornada", Texto_FR = "Fin de journée", Texto_IT = "Fine giornata" },
                new Motivo { Id = 3, Codigo = "MEDICO", Texto_ES = "Salida al médico", Texto_CA = "Sortida al metge", Texto_EN = "Doctor visit", Texto_EU = "Medikuarengana", Texto_GL = "Saída ao médico", Texto_FR = "Sortie chez le médecin", Texto_IT = "Uscita dal medico" },
                new Motivo { Id = 4, Codigo = "OTROS", Texto_ES = "Otros...", Texto_CA = "Altres...", Texto_EN = "Others...", Texto_EU = "Beste batzuk...", Texto_GL = "Outros...", Texto_FR = "Autres...", Texto_IT = "Altri..." }
            );

            // Relación para Solicitudes de Vacaciones
            modelBuilder.Entity<VacationRequest>()
                .HasOne(r => r.Usuario)
                .WithMany()
                .HasForeignKey(r => r.UsuarioId)
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}
