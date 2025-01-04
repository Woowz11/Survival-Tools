package woowz.lib.st.code.customelements.custom;

import com.mojang.logging.LogUtils;

public class LimitedInt {
    private int value;
    public final int min;
    public final int max;
    public final boolean hasmin;
    public final boolean hasmax;

    public LimitedInt(int defaultvalue, int min_, int max_){
        if(min_>max_){
            LogUtils.getLogger().error("Минимум ["+min_+"] не может быть больше максимума ["+max_+"]! LimitedInt("+defaultvalue+","+min_+","+max_+")");
            min = min_;
            max = min_;
        }else {
            min = min_;
            max = max_;
        }
        hasmin = true;
        hasmax = true;
        setValue(defaultvalue);
    }

    public LimitedInt(int defaultvalue, int idk, boolean thatmax){
        hasmax = thatmax;
        hasmin = !thatmax;
        if(thatmax){
            max = idk;
            min = 0;
        }else{
            min = idk;
            max = 0;
        }
        setValue(defaultvalue);
    }

    public LimitedInt(int defaultvalue, int min_){
        this(defaultvalue,min_,false);
    }

    public void setValue(int val){
        if(hasmax&&hasmin){
            value = Math.min(Math.max(val,min),max);
        }else{
            if(hasmax) {
                value = Math.min(val,max);
            }else if(hasmin){
                value = Math.max(val,min);
            }else{
                value = val;
            }
        }
    }

    public LimitedInt setValueNew(int val){
        if(hasmax&&hasmin){
            value = Math.min(Math.max(val,min),max);
        }else{
            if(hasmax) {
                value = Math.min(val,max);
            }else if(hasmin){
                value = Math.max(val,min);
            }else{
                value = val;
            }
        }
        return this;
    }

    public int getValue(){
        return value;
    }

    public String toString(){
        return value+"";
    }
}
