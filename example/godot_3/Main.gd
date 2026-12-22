extends Node


func _ready() -> void:
	Rating.init()
	
	var _o: int = Rating.connect("on_completed", self, "_on_completed")
	var _o2: int = Rating.connect("on_error", self, "_on_error")


func _on_error(error_code: String) -> void:
	print("Rating failed with error: " + error_code)


func _on_completed() -> void:
	print("Rating Completed")


func _on_Button_pressed() -> void:
	Rating.show()
