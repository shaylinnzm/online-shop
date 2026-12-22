# پروژه درس اصول طراحی نرم‌افزار - فاز ۲
**دانشگاه صنعتی امیرکبیر (پلی‌تکنیک تهران)**  
**استاد درس:** سرکار خانم دکتر هانیه فلاح   

## اعضای گروه
1. **شایلین ناظم** - ۴۰۱۱۳۷۰۲
2. **مجید سام سرند** - ۴۰۱۱۳۷۰۵

---

## معرفی سیستم
این پروژه یک سیستم فروشگاه آنلاین شیءگرا به زبان جاوا ۲۱ است که بر اساس ۳۶ داستان کاربری و با رعایت دقیق اصول **SOLID**، **Clean Code**، **Procedural Abstraction** و **Data Abstraction (ADT)** بازطراحی و پیاده‌سازی شده است.

## معماری و لایه‌بندی پروژه
پروژه از یک ساختار لایه‌ای تفکیک‌شده پیروی می‌کند:
* `model`: شامل موجودیت‌ها (Entities) مانند `User`, `Product`, `Order` و اشیاء مقداری (Value Objects) مانند `Money`, `Quantity`, `Address`.
* `repository`: انتزاع دسترسی به داده‌ها (`UserRepository`, `ProductRepository`, `OrderRepository`, `ReviewRepository`) جهت رعایت اصول DIP و SRP.
* `service`: مدیریت سناریوها و Use Caseها (`UserService`, `ProductService`, `OrderService`, `ReviewService`) به همراه ارائه‌دهندگان امنیت (`PasswordEncoder`) و پرداخت (`PaymentGateway`).
* `cli`: رابط تعاملی کاربر در خط فرمان کنسول (`StoreConsoleApp`).

## نحوه اجرای برنامه
پیش‌نیاز: جاوا ۲۱ (OpenJDK 21 LTS) و ابزار Maven.

```bash
# کامپایل پروژه
mvn clean compile

# اجرای برنامه
mvn exec:java -Dexec.mainClass="org.example.Main"
```
