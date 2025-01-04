package woowz.lib.st.code.customelements.base;

public class ID {
    public final String ID;
    public final String Rus;
    public final String Eng;

    public ID(String ID_, String Rus_, String Eng_){
        ID = ID_; Rus = Rus_; Eng = Eng_;
    }
    public ID(String ID_, String Rus_){
        this(ID_,Rus_,Rus_);
    }
    public ID(String ID_){
        this(ID_,ID_,ID_);
    }

    public ID AddToID(String ToID, String ToRus, String ToEng){
        return new ID(ID+ToID,Rus+ToRus,Eng+ToEng);
    }
}
