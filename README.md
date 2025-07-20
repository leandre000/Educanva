# Assignment Management System

A comprehensive web-based application for managing educational assignments, built with Java Spring Framework and MySQL database.

## 🎯 Project Overview

The Assignment Management System (AMS) is a robust web application designed to streamline the process of creating, submitting, and grading assignments in educational institutions. It provides separate interfaces for administrators, teachers, and students with role-based access control.

## ✨ Features

### 🔐 Authentication & Authorization
- Role-based access control (Admin, Teacher, Student)
- Secure password encryption using Spring Security
- Session management

### 📚 Course Management
- Create and manage courses
- Assign teachers to courses
- Enroll students in courses

### 🏫 Classroom Management
- Create classrooms for different academic years
- Manage student enrollments
- Organize assignments by classroom

### 📝 Assignment Management
- Create assignments with deadlines
- Upload assignment files
- Set course and classroom associations
- Track assignment status

### 📤 Submission System
- Students can submit assignments
- File upload support
- Submission date tracking
- Automatic deadline validation

### 📊 Grading & Feedback
- Teachers can grade submissions
- Provide detailed feedback
- Track student performance
- Export grades to PDF/Excel

### 🔔 Notification System
- Real-time notifications for users
- Assignment deadline reminders
- Grade notifications
- System announcements

### 📄 Reporting
- Generate PDF reports
- Export data to Excel
- Performance analytics
- Assignment statistics

## 🛠 Technology Stack

### Backend
- **Java 21** - Core programming language
- **Spring Framework 5.3.27** - Application framework
- **Spring Security 5.7.10** - Authentication and authorization
- **Spring MVC** - Web framework
- **Hibernate 5.6.15** - Object-relational mapping
- **Maven** - Dependency management and build tool

### Database
- **MySQL 8.0** - Relational database
- **HikariCP** - Connection pooling

### Frontend
- **JSP (Jakarta Server Pages)** - View templates
- **JSTL** - JSP Standard Tag Library
- **Bootstrap** - CSS framework (assumed)

### Additional Libraries
- **Lombok** - Reduces boilerplate code
- **Jackson** - JSON processing
- **iText PDF** - PDF generation
- **Apache POI** - Excel file generation
- **Commons FileUpload** - File upload handling
- **Jakarta Mail** - Email functionality
- **Logback** - Logging framework

## 📋 Prerequisites

Before running this application, ensure you have the following installed:

- **Java Development Kit (JDK) 21** or higher
- **Apache Maven 3.6+**
- **MySQL 8.0+**
- **Apache Tomcat 10+** (for Jakarta EE 9+ compatibility)
- **Git** (for version control)

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd assignment-management-system
```

### 2. Database Setup
1. Start your MySQL server
2. Create the database and tables:
```bash
mysql -u root -p < database/schema.sql
```

### 3. Configure Database Connection
1. Navigate to `src/main/resources/`
2. Create or update `application.properties` with your database credentials:
```properties
# Database Configuration
jdbc.driverClassName=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/assignment_management_system?useSSL=false&serverTimezone=UTC
jdbc.username=your_username
jdbc.password=your_password

# Hibernate Configuration
hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
hibernate.show_sql=true
hibernate.hbm2ddl.auto=update
```

### 4. Build the Project
```bash
mvn clean install
```

### 5. Deploy to Tomcat
1. Copy the generated WAR file from `target/assignment-management-system-1.0-SNAPSHOT.war`
2. Deploy it to your Tomcat server's `webapps` directory
3. Start Tomcat server

### 6. Access the Application
Open your web browser and navigate to:
```
http://localhost:8080/assignment-management-system
```

## 👥 User Roles & Permissions

### 🔧 Administrator
- Manage all users (create, edit, delete)
- Create and manage courses
- Create classrooms
- System-wide configuration
- View all assignments and submissions

### 👨‍🏫 Teacher
- Create and manage assignments
- Grade student submissions
- Provide feedback
- View enrolled students
- Generate reports for their courses

### 👨‍🎓 Student
- View assigned courses
- Submit assignments
- View grades and feedback
- Track submission deadlines
- Receive notifications

## 📁 Project Structure

```
assignment-management-system/
├── src/
│   └── main/
│       ├── java/com/ams/
│       │   ├── controller/     # REST controllers
│       │   ├── service/        # Business logic
│       │   ├── dao/           # Data access objects
│       │   ├── model/         # Entity classes
│       │   ├── config/        # Configuration classes
│       │   └── util/          # Utility classes
│       ├── resources/         # Configuration files
│       └── webapp/
│           └── WEB-INF/
│               ├── views/     # JSP pages
│               ├── web.xml    # Web configuration
│               ├── applicationContext.xml
│               └── dispatcher-servlet.xml
├── database/
│   └── schema.sql            # Database schema
├── pom.xml                   # Maven configuration
└── README.md                 # This file
```

## 🔧 Configuration

### Application Context
The main Spring configuration is in `src/main/webapp/WEB-INF/applicationContext.xml`, which includes:
- Database connection configuration
- Hibernate session factory setup
- Transaction management
- Security configuration

### Web Configuration
- `web.xml` - Servlet configuration
- `dispatcher-servlet.xml` - Spring MVC configuration

## 📊 Database Schema

The application uses the following main entities:
- **Users** - User accounts with role-based access
- **Courses** - Educational courses
- **Classrooms** - Academic year-based classrooms
- **Assignments** - Assignment details and files
- **Submissions** - Student submissions and grades
- **Notifications** - System notifications
- **User-Course/Classroom relationships** - Enrollment management

## 🧪 Testing

To run tests (if available):
```bash
mvn test
```

## 📝 API Documentation

The application provides RESTful APIs for:
- User management
- Course operations
- Assignment management
- Submission handling
- Grading operations

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

## 🔄 Version History

- **v1.0-SNAPSHOT** - Initial release with core functionality

---

**Note**: This is a snapshot version. For production deployment, ensure proper security configurations and environment-specific settings. 