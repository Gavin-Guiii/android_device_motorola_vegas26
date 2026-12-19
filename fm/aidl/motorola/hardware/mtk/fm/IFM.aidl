// Reconstructed from the stock motorola.hardware.mtk.fm-V1-ndk.so (vegas26).
// Method order = binder transaction code; all return the HAL status (int).
package motorola.hardware.mtk.fm;

import motorola.hardware.mtk.fm.IFMScanCallback;

@VintfStability
interface IFM {
    int FM_init();                                                               // 1
    int FM_get_cfgs(int idx);                                                    // 2
    int FM_open_dev(int idx);                                                    // 3
    int FM_close_dev(int idx);                                                   // 4
    int FM_pwr_up(int idx, int freq);                                            // 5
    int FM_pwr_down(int idx, int type);                                          // 6
    int FM_seek(int idx, int freq, int dir, out int[] newFreq, out boolean[] isTuned);   // 7
    int FM_scan(int idx, out char[] scanTbl, out int[] num, IFMScanCallback cb); // 8
    int FM_stop_scan(int idx, out boolean[] stopped);                            // 9
    int FM_tune(int idx, int freq);                                              // 10
    int FM_set_mute(int idx, int mute);                                          // 11
    int FM_is_fm_pwrup(int idx, out int[] pwrup);                                // 12
    int FM_is_rdsrx_support(int idx, out int[] supt);                            // 13
    int FM_turn_on_off_rds(int idx, int onoff);                                  // 14
    int FM_get_chip_id(int idx, out int[] chipId);                               // 15
    int FM_read_rds_data(int idx, out char[] rdsEvent);                          // 16
    int FM_get_pi(int idx, out char[] pi);                                       // 17
    int FM_get_ecc(int idx, out byte[] ecc);                                     // 18
    int FM_get_ps(int idx, out @utf8InCpp String[] ps, out int[] len);    // 19
    int FM_get_pty(int idx, out byte[] pty);                                     // 20
    int FM_get_rssi(int idx, out int[] rssi);                                    // 21
    int FM_get_rt(int idx, out @utf8InCpp String[] rt, out int[] len);    // 22
    int FM_active_af(int idx, char pi, out char[] retFreq);                      // 23
    int FM_active_ta(int idx, out char[] retFreq);                               // 24
    int FM_deactive_ta(int idx, out char[] retFreq);                             // 25
    int FM_ana_switch(int idx, int antenna);                                     // 26
    int FM_get_badratio(int idx, out int[] badratio);                            // 27
    int FM_get_stereomono(int idx, out int[] stemono);                           // 28
    int FM_set_stereomono(int idx, int stemono);                                 // 29
    int FM_get_caparray(int idx, out int[] caparray);                            // 30
    int FM_get_hw_info(int idx, out int[] info, out int[] len);           // 31
    int FM_Pre_Search(int idx, out boolean[] res);                               // 32
    int FM_Restore_Search(int idx);                                              // 33
    int FM_EMSetTH(int idx, int th, int value);                                  // 34
    int FM_EM_CQI_logger(int idx, char cycle);                                   // 35
    int FM_set_cust_band_boundary(int min, int max);                             // 36
    int FM_set_cust_seek_space(int space);                                       // 37
    int FM_set_cust_deemphasis(int value);                                       // 38
    int FM_set_region(int region);                                               // 39
    int FM_get_band_boundary(out int[] min, out int[] max);                      // 40
}
