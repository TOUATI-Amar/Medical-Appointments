<?php
header('Content-Type: application/json');
require_once 'db.php';

$action = isset($_GET['action']) ? $_GET['action'] : '';

switch ($action) {
    case 'register':
        $data = json_decode(file_get_contents('php0'), true);
        if (!$data) {
            $data = json_decode(file_get_contents('php://input'), true);
        }
        $username = isset($data['username']) ? $data['username'] : '';
        $password = isset($data['password']) ? $data['password'] : '';

        if (empty($username) || empty($password)) {
            echo json_encode(['success' => false, 'message' => 'Missing fields']);
            break;
        }

        $hash = hash('sha256', $password);
        try {
            $stmt = $pdo->prepare('INSERT INTO users (username, password_hash) VALUES (?, ?)');
            $stmt->execute([$username, $hash]);
            echo json_encode(['success' => true]);
        } catch (\PDOException $e) {
            echo json_encode(['success' => false, 'error' => 'Username already exists']);
        }
        break;

    case 'login':
        $data = json_decode(file_get_contents('php://input'), true);
        $username = isset($data['username']) ? $data['username'] : '';
        $password = isset($data['password']) ? $data['password'] : '';

        if (empty($username) || empty($password)) {
            echo json_encode(['success' => false, 'message' => 'Missing fields']);
            break;
        }

        $hash = hash('sha256', $password);
        $stmt = $pdo->prepare('SELECT * FROM users WHERE username = ? AND password_hash = ?');
        $stmt->execute([$username, $hash]);
        $user = $stmt->fetch();

        if ($user) {
            echo json_encode(['success' => true]);
        } else {
            echo json_encode(['success' => false, 'message' => 'Invalid credentials']);
        }
        break;

    case 'list':
        $stmt = $pdo->query('SELECT * FROM appointments ORDER BY id DESC');
        $appointments = $stmt->fetchAll();
        echo json_encode($appointments);
        break;

    case 'add':
        $data = json_decode(file_get_contents('php://input'), true);
        $lastName = isset($data['last_name']) ? $data['last_name'] : '';
        $firstName = isset($data['first_name']) ? $data['first_name'] : '';
        $email = isset($data['email']) ? $data['email'] : '';
        $phone = isset($data['phone']) ? $data['phone'] : '';
        $age = isset($data['age']) ? intval($data['age']) : 0;
        $sex = isset($data['sex']) ? $data['sex'] : '';
        $date = isset($data['date']) ? $data['date'] : '';

        $stmt = $pdo->prepare('INSERT INTO appointments (last_name, first_name, email, phone, age, sex, date) VALUES (?, ?, ?, ?, ?, ?, ?)');
        $success = $stmt->execute([$lastName, $firstName, $email, $phone, $age, $sex, $date]);
        echo json_encode(['success' => $success]);
        break;

    case 'delete':
        $data = json_decode(file_get_contents('php://input'), true);
        $id = isset($data['id']) ? intval($data['id']) : 0;

        $stmt = $pdo->prepare('DELETE FROM appointments WHERE id = ?');
        $success = $stmt->execute([$id]);
        echo json_encode(['success' => $success]);
        break;

    default:
        echo json_encode(['success' => false, 'error' => 'Invalid action']);
        break;
}
?>
