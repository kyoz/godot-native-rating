extends Node

signal on_error(error_code)
signal on_completed()

var rating: Object = null


# Change this to _ready() if you want automatically init
func init() -> void:
	if Engine.has_singleton("Rating"):
		rating = Engine.get_singleton("Rating")
		init_signals()


func init_signals() -> void:
	rating.connect("rating_error", self, "_on_error")
	rating.connect("rating_completed", self, "_on_completed")


func _on_error(error_code: String) -> void:
	emit_signal("on_error", error_code)


func _on_completed() -> void:
	emit_signal("on_completed")


func show() -> void:
	if not rating:
		not_found_plugin()
		return
	
	rating.show()


func not_found_plugin() -> void:
	print('[Rating] Not found plugin. Please ensure that you checked Rating plugin in the export template')
