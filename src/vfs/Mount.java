package src.vfs;

public class Mount {
	private String source;
	private String target;
	private String mode;
	
	public void setSource(String source) {
		this.source = source;
	}
	
	public String getSource() {
		return this.source;
	}
	
	public void setTarget(String target) {
		this.target = target;
	}
	
	public String getTarget() {
		return this.target;
	}
	
	public void setMode(String mode) {
		this.mode = mode;
	}
	
	public String getMode() {
		return this.mode;
	}
	
	public Mount(String source, String target, String mode) {
		setSource(source);
		setTarget(target);
		setMode(mode);
	} 
	
	
}