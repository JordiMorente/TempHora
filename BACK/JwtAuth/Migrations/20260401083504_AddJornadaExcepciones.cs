using System;
using Microsoft.EntityFrameworkCore.Metadata;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace WebApiAuth.Migrations
{
    /// <inheritdoc />
    public partial class AddJornadaExcepciones : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_USERS_JORNADAS_LABORALES_JornadaLaboralId",
                table: "USERS");

            migrationBuilder.DropTable(
                name: "JORNADAS_LABORALES_EXCEPCIONES");

            migrationBuilder.DropTable(
                name: "JORNADAS_LABORALES_MES");

            migrationBuilder.DropTable(
                name: "JORNADAS_LABORALES");

            migrationBuilder.DropIndex(
                name: "IX_USERS_JornadaLaboralId",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "DomingoHoras",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "JornadaLaboralId",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "Jornada_End_Week",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "Jornada_Start_Week",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "Jornada_Type",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "JuevesHoras",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "LunesHoras",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "MartesHoras",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "MiercolesHoras",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "SabadoHoras",
                table: "USERS");

            migrationBuilder.DropColumn(
                name: "ViernesHoras",
                table: "USERS");
        }
    }
}
