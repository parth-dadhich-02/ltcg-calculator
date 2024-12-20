package com.mutualFund.ltcg_calculator.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Table(name = "exit_load_details")
public class ExitLoadEntity {

    @Id
    @Column(name = "isin", nullable = false)
    protected String isin;

    @Column(name = "fund_name")
    protected String fundName;

    @Column(name = "exit_load_time")
    protected String exitLoadTime;

}
