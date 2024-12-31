package woowz.lib.st.code.customelements.custom;

import com.mojang.logging.LogUtils;

public class LimitedFloat {
    private float value;
    public final float min;
    public final float max;
    public final boolean hasmin;
    public final boolean hasmax;

    public LimitedFloat(float defaultvalue, float min_, float max_){
        if(min_>max_){
            LogUtils.getLogger().error("Минимум ["+min_+"] не может быть больше максимума ["+max_+"]! LimitedFloat("+defaultvalue+","+min_+","+max_+")");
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

    public LimitedFloat(float defaultvalue, float idk, boolean thatmax){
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

    public LimitedFloat(float defaultvalue, float min_){
        this(defaultvalue,min_,false);
    }

    public void setValue(float val){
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

    public LimitedFloat setValueNew(float val){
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

    public float getValue(){
        return value;
    }

    public String toString(){
        return value+"";
    }
}
