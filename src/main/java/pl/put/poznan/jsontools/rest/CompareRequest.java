package pl.put.poznan.jsontools.rest;

/** żądanie porównania dwóch tekstów */

public class CompareRequest {

    /** Pierwszy tekst */
    private String first;
    /** Drugi tekst */
    private String second;

    /** @return pierwszy tekst */
    public String getFirst() { return first; }

    /** @param first pierwszy tekst */
    public void setFirst(String first) { this.first = first; }

    /** @return drugi tekst */
    public String getSecond() { return second; }

    /** @param second drugi tekst */
    public void setSecond(String second) { this.second = second; }
}
