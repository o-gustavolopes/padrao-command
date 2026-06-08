package com.example.command;

public class TextEditor {

    private final StringBuilder buffer = new StringBuilder();

    public void insert(int position, String text) {
        validatePosition(position, true);
        if (text == null) {
            throw new IllegalArgumentException("texto não pode ser nulo");
        }
        buffer.insert(position, text);
    }

    public String delete(int start, int end) {
        validateRange(start, end);
        String removed = buffer.substring(start, end);
        buffer.delete(start, end);
        return removed;
    }

    public String replace(int start, int end, String replacement) {
        validateRange(start, end);
        if (replacement == null) {
            throw new IllegalArgumentException("replacement não pode ser nulo");
        }
        String removed = buffer.substring(start, end);
        buffer.replace(start, end, replacement);
        return removed;
    }

    public String getText() { return buffer.toString(); }

    public int length() { return buffer.length(); }

    private void validatePosition(int position, boolean inclusive) {
        int upper = inclusive ? buffer.length() : buffer.length() - 1;
        if (position < 0 || position > upper) {
            throw new IndexOutOfBoundsException(
                    "posição " + position + " fora dos limites [0, " + upper + "]");
        }
    }

    private void validateRange(int start, int end) {
        if (start < 0 || end > buffer.length() || start > end) {
            throw new IndexOutOfBoundsException(
                    "range inválido [" + start + ", " + end + ") para tamanho " + buffer.length());
        }
    }
}
