public class CommandParser{
    private ConcurrentCache cache;
    private String invalid = "(error) ERR unknown command";
 
    public CommandParser(ConcurrentCache cache){
        this.cache = cache;
    }

    public String parseAndExecute(String input){
        String inputs[] = input.trim().split("\\s+");

        if(inputs.length == 0) return invalid;
    
        String command = inputs[0].toUpperCase();
        switch(command){
            case "SET":
                if(inputs.length < 3) return invalid;
                if(inputs.length == 4) cache.set(inputs[1] , inputs[2] , inputs[3]);
                else cache.set(inputs[1], inputs[2]);
                return "OK";
            case "GET":
                if(inputs.length < 2) return invalid;
                return cache.get(inputs[1]);
            case "DELETE":

            default:
                return "UNKNOWN COMMAND";
        }        
    }
}