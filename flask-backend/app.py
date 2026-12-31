from flask import Flask

from config import Config
from database import initialize_database
from errors import register_error_handlers
from routes.auth import auth_bp
from routes.categories import categories_bp
from routes.coupons import coupons_bp
from routes.health import health_bp
from routes.reminders import reminders_bp


app = Flask(__name__)
app.config.from_object(Config)
initialize_database()
app.register_blueprint(health_bp)
app.register_blueprint(auth_bp)
app.register_blueprint(categories_bp)
app.register_blueprint(coupons_bp)
app.register_blueprint(reminders_bp)
register_error_handlers(app)


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=Config.DEBUG)
