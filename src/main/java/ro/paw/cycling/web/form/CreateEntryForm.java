package ro.paw.cycling.web.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.paw.cycling.dto.CreateEntryRequestDto;

import java.math.BigDecimal;

public class CreateEntryForm {

    @NotNull(message = "Kilometrii parcurși sunt obligatorii")
    @DecimalMin(value = "0.1", message = "Kilometrii parcurși trebuie să fie cel puțin 0.1 km")
    private BigDecimal loggedKm;

    @DecimalMin(value = "1.0", message = "Viteza medie trebuie să fie pozitivă")
    private BigDecimal avgSpeedKmh;

    @Size(max = 300, message = "Comentariul poate avea maxim 300 de caractere")
    private String comment;

    public BigDecimal getLoggedKm() { return loggedKm; }
    public void setLoggedKm(BigDecimal loggedKm) { this.loggedKm = loggedKm; }

    public BigDecimal getAvgSpeedKmh() { return avgSpeedKmh; }
    public void setAvgSpeedKmh(BigDecimal avgSpeedKmh) { this.avgSpeedKmh = avgSpeedKmh; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public CreateEntryRequestDto toDto() {
        return new CreateEntryRequestDto(loggedKm, avgSpeedKmh, comment);
    }
}
