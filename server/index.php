<?php
require_once 'db.php';
$stmt = $pdo->query('SELECT * FROM appointments ORDER BY id DESC');
$appointments = $stmt->fetchAll();
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Medical Appointments - Web Portal</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; background: #f4f6f9; color: #333; }
        h1 { color: #0066cc; }
        table { width: 100%; border-collapse: collapse; background: #fff; box-shadow: 0 2px 5px rgba(0,0,0,0.1); margin-top: 20px; }
        th, td { padding: 12px 15px; border: 1px solid #ddd; text-align: left; }
        th { background-color: #0066cc; color: white; }
        tr:nth-child(even) { background-color: #f9f9f9; }
    </style>
</head>
<body>
    <h1>Medical Appointments Portal (TP 10)</h1>
    <p>This web page displays appointments saved from the Android application via the REST web service.</p>
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Last Name</th>
                <th>First Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Age</th>
                <th>Sex</th>
                <th>Date</th>
            </tr>
        </thead>
        <tbody>
            <?php if (count($appointments) > 0): ?>
                <?php foreach ($appointments as $apt): ?>
                    <tr>
                        <td><?= htmlspecialchars($apt['id']) ?></td>
                        <td><?= htmlspecialchars($apt['last_name']) ?></td>
                        <td><?= htmlspecialchars($apt['first_name']) ?></td>
                        <td><?= htmlspecialchars($apt['email']) ?></td>
                        <td><?= htmlspecialchars($apt['phone']) ?></td>
                        <td><?= htmlspecialchars($apt['age']) ?></td>
                        <td><?= htmlspecialchars($apt['sex']) ?></td>
                        <td><?= htmlspecialchars($apt['date']) ?></td>
                    </tr>
                <?php endforeach; ?>
            <?php else: ?>
                <tr>
                    <td colspan="8" style="text-align: center;">No appointments found.</td>
                </tr>
            <?php endif; ?>
        </tbody>
    </table>
</body>
</html>
