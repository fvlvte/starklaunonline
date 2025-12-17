package me.falat.starklaunonline;

import com.badlogic.gdx.graphics.g2d.Batch;

//import java.util.logging.Level;
//import java.util.logging.Logger;

public class StateManager {
    protected State state;
    //protected Logger logger;

    public StateManager() {
        //this.logger = Logger.getLogger("StateManager");
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        //this.logger.log(Level.INFO, "Setting state to {0}", state.getName());
        if(this.state != null) {
            //this.logger.log(Level.INFO, "Destroying state {0}", this.state.getName());
            this.state.onDestroy(this);
        }
        this.state = state;
        //this.logger.log(Level.INFO, "Initializing state {0}", state.getName());
        this.state.onStart(this);
    }

    public void onRender(Batch batch) {
        if(this.state != null) {
            this.state.onRender(this, batch);
        }
    }

}
