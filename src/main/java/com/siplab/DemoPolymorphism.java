package com.siplab;

import com.siplab.model.Alat;
import com.siplab.model.AlatElektronik;
import com.siplab.model.AlatNonElektronik;
import com.siplab.model.Anggota;
import com.siplab.model.DetailPeminjaman;
import com.siplab.model.Dosen;
import com.siplab.model.Mahasiswa;
import com.siplab.model.Peminjaman;
import com.siplab.model.Petugas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Demo konsol Hari 1 (dijalankan lewat: mvn exec:java -Dexec.mainClass=com.siplab.DemoPolymorphism): membuktikan encapsulation, inheritance, dan polymorphism. */
public class DemoPolymorphism {
    public static void main(String[] args) {
        System.out.println("=== SIPLab - Demo Hari 1 ===");

        // 1. Polymorphism pada Anggota (upcasting + overriding)
        System.out.println("\n[1] Aturan anggota (overriding)");
        List<Anggota> daftarAnggota = new ArrayList<>();
        daftarAnggota.add(new Mahasiswa(1, "Budi Santoso", "081234567890", "202553091", "Sistem Informasi"));
        daftarAnggota.add(new Dosen(2, "Dr. Ani Wijaya", "081298765432", "0612058801", "Fakultas Teknik"));
        for (Anggota a : daftarAnggota) {
            System.out.printf("%-10s %-16s batas %d alat, lama pinjam %d hari%n",
                    a.getJenis(), a.getNama(), a.getBatasPinjam(), a.getLamaPinjam());
        }

        // 2. Polymorphism pada Alat (upcasting + dynamic binding)
        System.out.println("\n[2] Denda 2 hari x 1 unit (dynamic binding)");
        List<Alat> daftarAlat = new ArrayList<>();
        daftarAlat.add(new AlatElektronik("E01", "Multimeter Digital", 5));
        daftarAlat.add(new AlatNonElektronik("N01", "Penggaris Siku", 10));
        for (Alat alat : daftarAlat) {
            System.out.printf("%-20s Rp%,d%n", alat.getNama(), alat.hitungDenda(2, 1));
        }

        // 3. Transaksi: pinjam 3 hari, dikembalikan terlambat 2 hari
        System.out.println("\n[3] Simulasi peminjaman dan pengembalian");
        Petugas petugas = new Petugas(1, "admin", "admin123", "Petugas Lab");
        LocalDate tglPinjam = LocalDate.of(2026, 12, 14);
        Peminjaman p = new Peminjaman("PJM-0001", tglPinjam, daftarAnggota.get(0), petugas);
        p.tambahDetail(daftarAlat.get(0), 1);                 // overloading: (Alat, int)
        p.tambahDetail(new DetailPeminjaman(daftarAlat.get(1), 2)); // overloading: (Detail)
        System.out.println("Peminjam    : " + p.getAnggota());
        System.out.println("Jatuh tempo : " + p.getJatuhTempo());
        p.kembalikanSemua(p.getJatuhTempo().plusDays(2));
        System.out.println("Total denda : Rp" + String.format("%,d", p.getTotalDenda())
                + "  (1 elektronik x 2 hari x 5.000 + 2 non-elektronik x 2 hari x 2.000)");
        System.out.println("Status      : " + p.getStatus());

        // 4. Encapsulation: setter menolak nilai tidak sah
        System.out.println("\n[4] Validasi encapsulation");
        try {
            daftarAlat.get(0).setStok(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
        try {
            daftarAnggota.get(0).setNama("   ");
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }
    }
}
