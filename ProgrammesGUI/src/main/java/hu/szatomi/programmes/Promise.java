package hu.szatomi.programmes;

public record Promise(
        int partyId,
        String partyName,
        int programmeId,
        String programmeTitle,
        Integer programmeYear,
        int promiseId,
        String promiseTitle,
        String promiseDescription,
        String category) {

    public static Promise fromLine(String line) {
        String[] fields = line.split(",", -1);
        Integer year = fields[4].isBlank() ? null : Integer.valueOf(fields[4]);
        return new Promise(
                Integer.parseInt(fields[0]),
                fields[1],
                Integer.parseInt(fields[2]),
                fields[3],
                year,
                Integer.parseInt(fields[5]),
                fields[6],
                fields[7],
                fields[8]);
    }
}
