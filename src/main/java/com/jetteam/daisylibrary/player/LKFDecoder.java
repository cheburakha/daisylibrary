package com.jetteam.daisy.player;


/***/
public class LKFDecoder {
    /* Constants */
    private static final byte[] keyBytes = {39, 76, -63, -118, -63, 90, -124, 66, -69, 6, 101, 19, 102, 124, -44, 5};

    /* Variables */
    private byte[] srcBytes = null, destBytes = null;
    private int[] block = new int[128];
    private int[] keyInts = new int[4];

    /** Constructor */
    public LKFDecoder(byte[] srcBytes, byte[] destBytes) {
        this.srcBytes = srcBytes;
        this.destBytes = destBytes;
        bytesToInts(keyBytes, this.keyInts);
    }

    /** Key calculation for decrypting the XXTEA algorithm */
    private static int calcKey(int i, int i2, int i3, int i4, int i5, int[] iArr) {
        return (((i3 >>> 5) ^ (i2 << 2)) + ((i2 >>> 3) ^ (i3 << 4))) ^ ((i ^ i2) + (iArr[(i4 & 3) ^ i5] ^ i3));
    }

    /** Convert byte array to unsigned ints array (Little-endian order) */
    private static void bytesToInts(byte[] bArr, int[] iArr) {
        int i = 0;
        for (int i2 = 0; i2 < iArr.length; i2++) {
            iArr[i2] = (bArr[i] & 255) | ((bArr[i + 1] & 255) << 8) | ((bArr[i + 2] & 255) << 16) | ((bArr[i + 3] & 255) << 24);
            i += 4;
        }
    }

    /** Convert ints array into byte array */
    private static void intsToBytes(int[] iArr, byte[] bArr) {
        int i = 0;
        for (int i2 = 0; i2 < iArr.length; i2++) {
            bArr[i] = (byte) (iArr[i2] & 255);
            bArr[i + 1] = (byte) ((iArr[i2] >> 8) & 255);
            bArr[i + 2] = (byte) ((iArr[i2] >> 16) & 255);
            bArr[i + 3] = (byte) ((iArr[i2] >> 24) & 255);
            i += 4;
        }
    }

    /***/
    private static void decodeBlock(int[] iArr, int[] iArr2) {
        int[] iArr3;
        int length = iArr.length - 1;
        if (length >= 1) {
            if (iArr2.length < 4) {
                iArr3 = new int[4];
                System.arraycopy(iArr2, 0, iArr3, 0, iArr2.length);
            } else {
                iArr3 = iArr2;
            }
            int i = iArr[length];
            int i2 = iArr[0];
            // Do a 3-round decryption for XXTEA algorithm
            for (int i3 = -626627285; i3 != 0; i3 -= -1640531527) {
                int i4 = (i3 >>> 2) & 3;
                int i5 = length;
                while (i5 > 0) {
                    i2 = iArr[i5] - calcKey(i3, i2, iArr[i5 - 1], i5, i4, iArr3);
                    iArr[i5] = i2;
                    i5--;
                }
                i2 = iArr[0] - calcKey(i3, i2, iArr[length], i5, i4, iArr3);
                iArr[0] = i2;
            }
        }
    }

    /***/
    public void decode() {
        bytesToInts(this.srcBytes, this.block);
        decodeBlock(this.block, this.keyInts);
        intsToBytes(this.block, this.destBytes);
    }
}
