/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author rindaaaa
 */
import exception.JadwalBentrokException;
import exception.PembayaranGagalException;
import exception.SiLapangException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import model.Lapangan;
import model.LapanganBadminton;
import model.LapanganBasket;
import model.LapanganFutsal;
import model.Penyewa;
import model.Reservasi;
import payment.Pembayaran;
import payment.PembayaranQRIS;
import payment.PembayaranTunai;
import repository.InMemoryRepository;
import repository.Repository;
import service.ReservasiService;

public class App {

    private static final Scanner scanner = new Scanner(System.in);
    private static int nomorUrut = 1;

    public static void main(String[] args) {
        // Repository utama untuk sesi input manual (Menu 1 & 2)
        Repository<Reservasi, String> repoManual = new InMemoryRepository<>(Reservasi::getKode);
        ReservasiService serviceManual = new ReservasiService(repoManual);

        Lapangan[] daftarLapangan = {
            new LapanganFutsal("L01", "Futsal A", 100000),
            new LapanganBadminton("L02", "Badminton B", 60000),
            new LapanganBasket("L03", "Basket C", 120000)
        };

        boolean jalan = true;
        while (jalan) {
            System.out.println("\n==========================================");
            System.out.println("       SISTEM RESERVASI SILAPANG v4       ");
            System.out.println("==========================================");
            System.out.println("1. Buat Reservasi Baru (Input Manual)");
            System.out.println("2. Lihat Daftar Reservasi");
            System.out.println("3. Jalankan Demo Otomatis (Skenario v4)");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu (0-3): ");

            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1":
                    prosesBuatReservasi(serviceManual, daftarLapangan);
                    break;
                case "2":
                    tampilkanSemuaReservasi(serviceManual);
                    break;
                case "3":
                    jalankanDemoOtomatis();
                    break;
                case "0":
                    jalan = false;
                    System.out.println("Terima kasih telah menggunakan SiLapang.");
                    break;
                default:
                    System.out.println("[!] Pilihan tidak valid. Masukkan angka 0 sampai 3.");
            }
        }
        scanner.close();
    }

    private static void prosesBuatReservasi(ReservasiService service, Lapangan[] daftarLapangan) {
        try {
            System.out.println("\n--- FORM RESERVASI BARU ---");

            System.out.print("Nama Penyewa: ");
            String nama = scanner.nextLine().trim();
            if (nama.isEmpty()) {
                System.out.println("[GAGAL] Nama penyewa tidak boleh kosong.");
                return;
            }
            Penyewa penyewa = new Penyewa("U" + String.format("%02d", nomorUrut), nama);

            System.out.println("Pilih Lapangan:");
            System.out.println("  1. L01 - Futsal A (Rp100.000/jam)");
            System.out.println("  2. L02 - Badminton B (Rp60.000/jam)");
            System.out.println("  3. L03 - Basket C (Rp120.000/jam)");
            System.out.print("Nomor lapangan (1-3): ");
            int idxLapangan = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idxLapangan < 0 || idxLapangan >= daftarLapangan.length) {
                System.out.println("[GAGAL] Pilihan lapangan harus 1 sampai 3.");
                return;
            }
            Lapangan lapangan = daftarLapangan[idxLapangan];

            System.out.print("Tanggal main (YYYY-MM-DD, contoh 2026-12-01): ");
            LocalDate tanggal = LocalDate.parse(scanner.nextLine().trim());

            System.out.print("Jam mulai (0-23, contoh 19): ");
            int jamMulai = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Durasi main (jam, contoh 2): ");
            int durasi = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("Pilih Metode Pembayaran:");
            System.out.println("  1. QRIS");
            System.out.println("  2. Tunai");
            System.out.print("Pilihan (1-2): ");
            String pilihBayar = scanner.nextLine().trim();
            Pembayaran metode;
            if (pilihBayar.equals("1")) {
                metode = new PembayaranQRIS();
            } else if (pilihBayar.equals("2")) {
                metode = new PembayaranTunai();
            } else {
                System.out.println("[GAGAL] Metode pembayaran tidak dikenali.");
                return;
            }

            String kodeReservasi = "RSV-" + String.format("%02d", nomorUrut);
            Reservasi hasil = service.buatReservasi(
                    kodeReservasi, penyewa, lapangan, tanggal, jamMulai, durasi, metode
            );
            nomorUrut++;

            System.out.println("\n[SUKSES] Reservasi berhasil dibuat!");
            System.out.println("Kode   : " + hasil.getKode());
            System.out.println("Status : " + hasil.getStatus());

        } catch (DateTimeParseException e) {
            System.out.println("[DITANGANI] Format tanggal salah. Gunakan YYYY-MM-DD (contoh: 2026-12-01).");
        } catch (NumberFormatException e) {
            System.out.println("[DITANGANI] Input pilihan, jam, dan durasi harus berupa angka bulat.");
        } catch (JadwalBentrokException e) {
            System.out.println("[DITANGANI] Jadwal bentrok pada lapangan " + e.getKodeLapangan() + ": " + e.getMessage());
        } catch (PembayaranGagalException e) {
            System.out.println("[DITANGANI] Pembayaran gagal: " + e.getMessage());
        } catch (SiLapangException | IllegalArgumentException e) {
            System.out.println("[DITANGANI] Validasi gagal: " + e.getMessage());
        }
    }

    private static void tampilkanSemuaReservasi(ReservasiService service) {
        System.out.println("\n--- DAFTAR RESERVASI (SESI MANUAL) ---");
        List<Reservasi> semua = service.lihatSemuaReservasi();
        if (semua.isEmpty()) {
            System.out.println("(Belum ada reservasi tercatat)");
            return;
        }
        for (Reservasi r : semua) {
            System.out.println("- " + r);
        }
    }

    

    private static void jalankanDemoOtomatis() {
        System.out.println("\n=== MENJALANKAN DEMO OTOMATIS SILAPANG v4 ===");

        // Menggunakan repository terpisah (sandbox) agar aman dijalankan berulang kali
        Repository<Reservasi, String> repoDemo = new InMemoryRepository<>(Reservasi::getKode);
        ReservasiService serviceDemo = new ReservasiService(repoDemo);

        Lapangan futsal = new LapanganFutsal("L01", "Futsal A", 100000);
        Lapangan badminton = new LapanganBadminton("L02", "Badminton B", 60000);
        Lapangan basket = new LapanganBasket("L03", "Basket C", 120000);
        Penyewa penyewa = new Penyewa("U01", "Nafis");
        LocalDate tanggalDemo = LocalDate.of(2026, 11, 26);

        jalankanSkenarioSukses(serviceDemo, penyewa, futsal, badminton, basket, tanggalDemo);
        jalankanSkenarioGalat(serviceDemo, penyewa, futsal, tanggalDemo);

        System.out.println("=== DEMO OTOMATIS SELESAI ===");
    }

    private static void jalankanSkenarioSukses(
            ReservasiService service,
            Penyewa penyewa,
            Lapangan futsal,
            Lapangan badminton,
            Lapangan basket,
            LocalDate tanggal) {

        System.out.println("\n[1] Skenario Sukses (3 Jenis Lapangan):");
        try {
            Reservasi r1 = service.buatReservasi("DEMO-01", penyewa, futsal, tanggal, 19, 2, new PembayaranQRIS());
            Reservasi r2 = service.buatReservasi("DEMO-02", penyewa, badminton, tanggal, 10, 2, new PembayaranTunai());
            Reservasi r3 = service.buatReservasi("DEMO-03", penyewa, basket, tanggal, 14, 3, new PembayaranQRIS());

            System.out.println("  - Berhasil: " + r1);
            System.out.println("  - Berhasil: " + r2);
            System.out.println("  - Berhasil: " + r3);
        } catch (SiLapangException | IllegalArgumentException e) {
            System.out.println("  - Gagal tidak terduga: " + e.getMessage());
        }
    }

    private static void jalankanSkenarioGalat(
            ReservasiService service,
            Penyewa penyewa,
            Lapangan futsal,
            LocalDate tanggal) {

        System.out.println("\n[2] Skenario Galat (Uji Deteksi Jadwal Bentrok):");
        try {
            service.buatReservasi("DEMO-04", penyewa, futsal, tanggal, 20, 1, new PembayaranTunai());
        } catch (JadwalBentrokException e) {
            System.out.println("  [DITANGANI] Jadwal bentrok pada lapangan " + e.getKodeLapangan() + ": " + e.getMessage());
        } catch (SiLapangException | IllegalArgumentException e) {
            System.out.println("  [DITANGANI] Galat lain: " + e.getMessage());
        }
    }
}