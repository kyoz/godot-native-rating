extends Node


func _ready() -> void:
	Rating.init()
	Rating.on_completed.connect(_on_completed)
	Rating.on_error.connect(_on_error)


func _on_error(error_code: String) -> void:
	print("Rating failed with error: " + error_code)


func _on_completed() -> void:
	print("Rating Completed")


func _on_button_pressed() -> void:
	Rating.show()
