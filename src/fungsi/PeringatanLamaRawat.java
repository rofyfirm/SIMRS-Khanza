package fungsi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Peringatan lama rawat pasien ranap yang belum pulang : hari ke-28 s.d. 42 berupa pengingat,
 * mulai hari ke-43 dan ke-104 berupa pengisian WHODAS 2.0 yang statusnya dihitung terpisah.
 * Hari ke-1 adalah tanggal masuk kamar pertama, sehingga pindah kamar tidak mengulang hitungan.
 */
public class PeringatanLamaRawat {
    private final int hari;
    private boolean ada43=false,ada104=false;

    public PeringatanLamaRawat(int hari,boolean ada43,boolean ada104) {
        this.hari=hari;
        this.ada43=ada43;
        this.ada104=ada104;
    }

    public int getHari() {
        return hari;
    }

    public boolean isWhodasBelumDiisi() {
        return !getTitikBelumDiisi().equals("");
    }

    /** Titik waktu WHODAS paling awal yang sudah jatuh tempo tetapi belum diisi : "43", "104" atau "" */
    public String getTitikBelumDiisi() {
        if(hari>=43&&ada43==false){
            return "43";
        }else if(hari>=104&&ada104==false){
            return "104";
        }
        return "";
    }

    public String getPesan() {
        if(hari>=28&&hari<=42){
            return "Dirawat lebih dari 28 hari";
        }else if(hari>=104&&ada43==false&&ada104==false){
            return "WHODAS hari ke-43 & 104 belum diisi";
        }else if(isWhodasBelumDiisi()){
            return "WHODAS hari ke-"+getTitikBelumDiisi()+" belum diisi";
        }
        return "";
    }

    /** Peringatan satu pasien, null bila pasien sudah pulang */
    public static PeringatanLamaRawat cari(String norawat) {
        return muat(norawat).get(norawat);
    }

    /** Peringatan semua pasien ranap yang belum pulang, dengan kunci no_rawat */
    public static Map<String,PeringatanLamaRawat> semua() {
        return muat("");
    }

    private static Map<String,PeringatanLamaRawat> muat(String norawat) {
        Map<String,PeringatanLamaRawat> hasil=new HashMap<>();
        Connection koneksi=koneksiDB.condb();
        String filter=norawat.equals("")?"":" and aktif.no_rawat=?";
        try (PreparedStatement ps=koneksi.prepareStatement(
                "select aktif.no_rawat,datediff(curdate(),min(semua.tgl_masuk))+1 as hari from kamar_inap aktif "+
                "inner join kamar_inap semua on semua.no_rawat=aktif.no_rawat where aktif.stts_pulang='-'"+filter+" group by aktif.no_rawat")) {
            if(!norawat.equals("")){
                ps.setString(1,norawat);
            }
            try (ResultSet rs=ps.executeQuery()) {
                while(rs.next()){
                    hasil.put(rs.getString("no_rawat"),new PeringatanLamaRawat(rs.getInt("hari"),false,false));
                }
            }
        } catch (Exception e) {
            System.out.println("Notif Lama Rawat : "+e);
        }

        try (PreparedStatement ps=koneksi.prepareStatement(
                "select distinct whodas_ranap.no_rawat,whodas_ranap.titik_waktu from whodas_ranap "+
                "inner join kamar_inap aktif on aktif.no_rawat=whodas_ranap.no_rawat where aktif.stts_pulang='-'"+filter)) {
            if(!norawat.equals("")){
                ps.setString(1,norawat);
            }
            try (ResultSet rs=ps.executeQuery()) {
                while(rs.next()){
                    PeringatanLamaRawat data=hasil.get(rs.getString("no_rawat"));
                    if(data!=null){
                        if(rs.getString("titik_waktu").equals("43")){
                            data.ada43=true;
                        }else{
                            data.ada104=true;
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif WHODAS : "+e);
        }
        return hasil;
    }
}
