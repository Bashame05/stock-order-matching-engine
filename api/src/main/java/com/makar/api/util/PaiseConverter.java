package com.makar.api.util;

import java.math.BigDecimal;

public class PaiseConverter {
    private final long tickSizePaise;
    public PaiseConverter(long tickSizePaise) {
        if(tickSizePaise <= 0){
            throw new IllegalArgumentException("tickSizePaise must be greater than 0.");
        }
        this.tickSizePaise = tickSizePaise;
    }

    public long toPaise(BigDecimal price){
        long pricePaise;
        try{
            pricePaise = (price.multiply(BigDecimal.valueOf(100))).longValueExact();
        }catch(ArithmeticException e){
            throw new IllegalArgumentException("Price can only have two decimals");
        }
        if(pricePaise<=0){
            throw new IllegalArgumentException("Price can not be less or equal than zero");
        }
        if(pricePaise%tickSizePaise!=0){
            throw new IllegalArgumentException("Price should be a multiple of tick size Rs."+ BigDecimal.valueOf(tickSizePaise,2));
        }
        return pricePaise;
    }
    public BigDecimal toRupees(long price){
        return BigDecimal.valueOf(price,2);
    }
}
