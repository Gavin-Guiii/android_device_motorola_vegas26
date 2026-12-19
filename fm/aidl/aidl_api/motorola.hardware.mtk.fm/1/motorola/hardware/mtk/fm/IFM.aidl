// Reconstructed from the stock motorola.hardware.mtk.fm-V1-ndk.so (vegas26).
// Method order = binder transaction code; all return the HAL status (int).
///////////////////////////////////////////////////////////////////////////////
// THIS FILE IS IMMUTABLE. DO NOT EDIT IN ANY CASE.                          //
///////////////////////////////////////////////////////////////////////////////

// This file is a snapshot of an AIDL file. Do not edit it manually. There are
// two cases:
// 1). this is a frozen version file - do not edit this in any case.
// 2). this is a 'current' file. If you make a backwards compatible change to
//     the interface (from the latest frozen version), the build system will
//     prompt you to update this file with `m <name>-update-api`.
//
// You must not make a backward incompatible change to any AIDL file built
// with the aidl_interface module type with versions property set. The module
// type is used to build AIDL files in a way that they can be used across
// independently updatable components of the system. If a device is shipped
// with such a backward incompatible change, it has a high risk of breaking
// later when a module using the interface is updated, e.g., Mainline modules.

package motorola.hardware.mtk.fm;
@VintfStability
interface IFM {
  int FM_init();
  int FM_get_cfgs(int idx);
  int FM_open_dev(int idx);
  int FM_close_dev(int idx);
  int FM_pwr_up(int idx, int freq);
  int FM_pwr_down(int idx, int type);
  int FM_seek(int idx, int freq, int dir, out int[] newFreq, out boolean[] isTuned);
  int FM_scan(int idx, out char[] scanTbl, out int[] num, motorola.hardware.mtk.fm.IFMScanCallback cb);
  int FM_stop_scan(int idx, out boolean[] stopped);
  int FM_tune(int idx, int freq);
  int FM_set_mute(int idx, int mute);
  int FM_is_fm_pwrup(int idx, out int[] pwrup);
  int FM_is_rdsrx_support(int idx, out int[] supt);
  int FM_turn_on_off_rds(int idx, int onoff);
  int FM_get_chip_id(int idx, out int[] chipId);
  int FM_read_rds_data(int idx, out char[] rdsEvent);
  int FM_get_pi(int idx, out char[] pi);
  int FM_get_ecc(int idx, out byte[] ecc);
  int FM_get_ps(int idx, out @utf8InCpp String[] ps, out int[] len);
  int FM_get_pty(int idx, out byte[] pty);
  int FM_get_rssi(int idx, out int[] rssi);
  int FM_get_rt(int idx, out @utf8InCpp String[] rt, out int[] len);
  int FM_active_af(int idx, char pi, out char[] retFreq);
  int FM_active_ta(int idx, out char[] retFreq);
  int FM_deactive_ta(int idx, out char[] retFreq);
  int FM_ana_switch(int idx, int antenna);
  int FM_get_badratio(int idx, out int[] badratio);
  int FM_get_stereomono(int idx, out int[] stemono);
  int FM_set_stereomono(int idx, int stemono);
  int FM_get_caparray(int idx, out int[] caparray);
  int FM_get_hw_info(int idx, out int[] info, out int[] len);
  int FM_Pre_Search(int idx, out boolean[] res);
  int FM_Restore_Search(int idx);
  int FM_EMSetTH(int idx, int th, int value);
  int FM_EM_CQI_logger(int idx, char cycle);
  int FM_set_cust_band_boundary(int min, int max);
  int FM_set_cust_seek_space(int space);
  int FM_set_cust_deemphasis(int value);
  int FM_set_region(int region);
  int FM_get_band_boundary(out int[] min, out int[] max);
}
