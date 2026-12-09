package src.vfs;

public class VirtualFile {
	private String path;
	private String content;
	private String mode;
	
	public void setPath(String path) {
		this.path = path;
	}
	
	public String getPath() {
		return this.path;
	}
	
	public void setContent(String content) {
		this.content = content;
	}
	
	public String getContent() {
		return this.content;
	}
	
	public void setMode(String mode) {
		this.mode = mode;
	}
	
	public String getMode() {
		return this.mode;
	}
	
	public VirtualFile(String path, String content, String mode) {
		setPath(path);
		setContent(content);
		setMode(mode);
	} 
	
	
}