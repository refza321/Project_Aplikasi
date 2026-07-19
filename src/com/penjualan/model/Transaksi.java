package com.penjualan.model;

import java.util.Date;
import java.util.List;

/**
 * Model class untuk entitas Transaksi.
 * TODO: Tambahkan field dan constructor sesuai struktur tabel database.
 */
public class Transaksi {

    private int id;
    private String kodeTransaksi;
    private Date tanggalTransaksi;
    private Pelanggan pelanggan;
    private User user;
    private double totalHarga;
    private List<DetailTransaksi> detailTransaksiList;

    public Transaksi() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public Date getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public void setTanggalTransaksi(Date tanggalTransaksi) {
        this.tanggalTransaksi = tanggalTransaksi;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public List<DetailTransaksi> getDetailTransaksiList() {
        return detailTransaksiList;
    }

    public void setDetailTransaksiList(List<DetailTransaksi> detailTransaksiList) {
        this.detailTransaksiList = detailTransaksiList;
    }
}
