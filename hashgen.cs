using System;
using Microsoft.AspNetCore.Identity;

class Program {
    static void Main() {
        var hasher = new PasswordHasher<object>();
        var user = new object();
        Console.WriteLine("PASS=" + hasher.HashPassword(user, "1111"));
        Console.WriteLine("PIN=" + hasher.HashPassword(user, "1234"));
    }
}
