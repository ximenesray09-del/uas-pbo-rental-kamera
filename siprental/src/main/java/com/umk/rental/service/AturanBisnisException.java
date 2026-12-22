package com.umk.rental.service;

/** Dilempar saat aturan bisnis dilanggar (batas sewa, stok tidak cukup, dsb.). */
public class AturanBisnisException extends RuntimeException {
    public AturanBisnisException(String pesan) {
        super(pesan);
    }
}
