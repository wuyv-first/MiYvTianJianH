package com.miyvtianjianh.service.impl;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

final class VectorCodec {

    private VectorCodec() {
    }

    static byte[] toBytes(float[] vector) {
        if (vector == null || vector.length == 0) return null;
        ByteBuffer buffer = ByteBuffer.allocate(vector.length * Float.BYTES).order(ByteOrder.LITTLE_ENDIAN);
        for (float v : vector) {
            buffer.putFloat(v);
        }
        return buffer.array();
    }

    static float[] toVector(byte[] bytes) {
        if (bytes == null || bytes.length < Float.BYTES) return null;
        int dimension = bytes.length / Float.BYTES;
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        float[] vector = new float[dimension];
        for (int i = 0; i < dimension; i++) {
            vector[i] = buffer.getFloat();
        }
        return vector;
    }

    static float cosine(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) return -1f;
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += (double) a[i] * b[i];
            normA += (double) a[i] * a[i];
            normB += (double) b[i] * b[i];
        }
        if (normA == 0.0 || normB == 0.0) return -1f;
        return (float) (dot / (Math.sqrt(normA) * Math.sqrt(normB)));
    }
}