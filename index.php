<?php
session_start();
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST");
header("Access-Control-Allow-Origin: *");

$action = isset($_GET['action']) ? $_GET['action'] : '';
$configDir = __DIR__ . '/../config';
$paramPath = $configDir . '/param.json';
$dbPath = $configDir . '/bd.json';
$sqlDir = __DIR__ . '/../bd/';

$input = json_decode(file_get_contents('php://input'), true);

function getPDO($dbPath) {
    if (!file_exists($dbPath)) {
        return null;
    }
    $config = json_decode(file_get_contents($dbPath), true);
    if (!$config) return null;

    try {
        $dsn = "mysql:host=" . $config['db_host'] . ";dbname=" . $config['db_name'] . ";charset=utf8mb4";
        $pdo = new PDO($dsn, $config['db_user'], $config['db_pass'] ?? "");
        $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        return $pdo;
    } catch (Exception $e) {
        return null;
    }
}

function executeSqlFile($pdo, $filePath) {
    if (!file_exists($filePath)) return;

    $content = file_get_contents($filePath);
    
    if (strpos($content, 'DELIMITER $$') !== false) {
        $content = str_replace(['DELIMITER $$', 'DELIMITER ;'], '', $content);
        $queries = explode('$$', $content);
    } else {
        $queries = explode(';', $content);
    }

    foreach ($queries as $query) {
        $query = trim($query);
        if (!empty($query)) {
            try {
                $pdo->exec($query);
            } catch (PDOException $e) {
            }
        }
    }
}

switch ($action) {
    case 'get_config':
        if (file_exists($paramPath)) {
            echo file_get_contents($paramPath);
        } else {
            echo json_encode([
                "primary_color" => "#ffffff",
                "background_color" => "#000000",
                "company_name" => "Byflash"
            ]);
        }
        break;

    case 'check_db':
        $dbConfigured = false;
        if (file_exists($dbPath)) {
            $content = json_decode(file_get_contents($dbPath), true);
            if (!empty($content['db_host']) && !empty($content['db_name'])) {
                $dbConfigured = true;
            }
        }

        $themeConfigured = false;
        if (file_exists($paramPath)) {
            $params = json_decode(file_get_contents($paramPath), true);
            if (isset($params['setup_complete']) && $params['setup_complete'] === true) {
                $themeConfigured = true;
            }
        }

        echo json_encode([
            "db_configured" => $dbConfigured,
            "theme_configured" => $themeConfigured
        ]);
        break;

    case 'configure_db':
        if (!isset($input['db_host'], $input['db_name'], $input['db_user'])) {
            http_response_code(400);
            echo json_encode(["status" => "error", "message" => "Champs manquants"]);
            exit;
        }

        $dbConfig = [
            "db_host" => $input['db_host'],
            "db_name" => $input['db_name'],
            "db_user" => $input['db_user'],
            "db_pass" => $input['db_pass'] ?? ""
        ];

        if (!is_dir($configDir)) mkdir($configDir, 0777, true);
        
        if (!file_put_contents($dbPath, json_encode($dbConfig, JSON_PRETTY_PRINT))) {
            http_response_code(500);
            echo json_encode(["status" => "error", "message" => "Impossible d'écrire le fichier de configuration"]);
            exit;
        }

        try {
            $pdo = getPDO($dbPath);
            if (!$pdo) throw new Exception("Connexion impossible");

            $sqlFiles = [
                'script_tables.sql',
                'script_insert.sql',
                'fonctions.sql',
                'procedure.sql',
                'Trigger.sql'
            ];

            foreach ($sqlFiles as $file) {
                executeSqlFile($pdo, $sqlDir . $file);
            }

            echo json_encode(["status" => "success", "message" => "Base de données installée"]);

        } catch (Exception $e) {
            if (file_exists($dbPath)) unlink($dbPath);
            
            http_response_code(500);
            echo json_encode([
                "status" => "error", 
                "message" => "Erreur BDD : " . $e->getMessage()
            ]);
        }
        break;

    case 'configure_theme':
        if (!isset($input['company_name'])) {
            http_response_code(400);
            echo json_encode(["status" => "error", "message" => "Nom de l'entreprise manquant"]);
            exit;
        }

        $themeConfig = [
            "company_name" => $input['company_name'],
            "primary_color" => $input['primary_color'] ?? "#ffffff",
            "background_color" => $input['background_color'] ?? "#000000",
            "secondary_color" => $input['secondary_color'] ?? "#9ca3af",
            "accent_color" => $input['accent_color'] ?? "#404040",
            "surface_color" => $input['surface_color'] ?? "#171717",
            "setup_complete" => true
        ];

        if (!is_dir($configDir)) mkdir($configDir, 0777, true);

        if (file_put_contents($paramPath, json_encode($themeConfig, JSON_PRETTY_PRINT))) {
            echo json_encode(["status" => "success", "message" => "Thème enregistré"]);
        } else {
            http_response_code(500);
            echo json_encode(["status" => "error", "message" => "Impossible d'écrire param.json"]);
        }
        break;

    case 'login':
        $email = $input['email'] ?? '';
        $password = $input['password'] ?? '';

        $pdo = getPDO($dbPath);
        if (!$pdo) {
            echo json_encode(["status" => "error", "message" => "Erreur de connexion BDD"]);
            exit;
        }

        $stmt = $pdo->prepare("SELECT * FROM UTILISATEUR WHERE emailUtilisateur = ?");
        $stmt->execute([$email]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($user && (password_verify($password, $user['motDePasse']) || $password === $user['motDePasse'])) {
            $_SESSION['user_id'] = $user['idUtilisateur'];
            $_SESSION['user_role'] = $user['roleUtilisateur']; // Le rôle est stocké ici
            $_SESSION['user_name'] = $user['prenomUtilisateur'] . ' ' . $user['nomUtilisateur'];
            
            // AJOUT : On renvoie le role au JS
            echo json_encode([
                "status" => "success", 
                "user" => $_SESSION['user_name'], 
                "role" => $_SESSION['user_role']
            ]);
        } else {
            echo json_encode(["status" => "error", "message" => "Identifiants incorrects"]);
        }
        break;

    case 'get_profile':
        if (!isset($_SESSION['user_id'])) {
            http_response_code(401);
            echo json_encode(["status" => "error", "message" => "Non connecté"]);
            exit;
        }

        $pdo = getPDO($dbPath);
        $stmt = $pdo->prepare("SELECT nomUtilisateur, prenomUtilisateur, emailUtilisateur, roleUtilisateur FROM UTILISATEUR WHERE idUtilisateur = ?");
        $stmt->execute([$_SESSION['user_id']]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($user) {
            echo json_encode(["status" => "success", "data" => $user]);
        } else {
            echo json_encode(["status" => "error", "message" => "Utilisateur introuvable"]);
        }
        break;

    case 'update_profile':
        if (!isset($_SESSION['user_id'])) {
            http_response_code(401);
            echo json_encode(["status" => "error", "message" => "Non connecté"]);
            exit;
        }

        $input = json_decode(file_get_contents('php://input'), true);
        $currentPassword = $input['current_password'] ?? '';
        $newEmail = $input['email'] ?? '';
        $newPassword = $input['new_password'] ?? '';

        if (empty($currentPassword)) {
            echo json_encode(["status" => "error", "message" => "Mot de passe actuel requis pour valider les changements."]);
            exit;
        }

        $pdo = getPDO($dbPath);

        $stmt = $pdo->prepare("SELECT motDePasse FROM UTILISATEUR WHERE idUtilisateur = ?");
        $stmt->execute([$_SESSION['user_id']]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!$user || (!password_verify($currentPassword, $user['motDePasse']) && $currentPassword !== $user['motDePasse'])) {
            echo json_encode(["status" => "error", "message" => "Mot de passe actuel incorrect."]);
            exit;
        }

        $updates = [];
        $params = [];

        if (!empty($newEmail)) {
            $updates[] = "emailUtilisateur = ?";
            $params[] = $newEmail;
        }

        if (!empty($newPassword)) {
            $updates[] = "motDePasse = ?";
            $params[] = password_hash($newPassword, PASSWORD_DEFAULT);
        }

        if (empty($updates)) {
            echo json_encode(["status" => "warning", "message" => "Aucune modification demandée."]);
            exit;
        }

        $sql = "UPDATE UTILISATEUR SET " . implode(", ", $updates) . " WHERE idUtilisateur = ?";
        $params[] = $_SESSION['user_id'];
        
        try {
            $updateStmt = $pdo->prepare($sql);
            $updateStmt->execute($params);
            echo json_encode(["status" => "success", "message" => "Profil mis à jour avec succès."]);
        } catch (PDOException $e) {
            echo json_encode(["status" => "error", "message" => "Erreur lors de la mise à jour."]);
        }
        break;

    case 'check_auth':
        if (isset($_SESSION['user_id'])) {
            // AJOUT : On renvoie le role au JS
            echo json_encode([
                "authenticated" => true, 
                "user" => $_SESSION['user_name'], 
                "role" => $_SESSION['user_role']
            ]);
        } else {
            echo json_encode(["authenticated" => false]);
        }
        break;

    case 'create_admin':
        $pdo = getPDO($dbPath);
        if (!$pdo) {
            http_response_code(500);
            echo json_encode(["status" => "error", "message" => "Impossible de se connecter à la BDD"]);
            exit;
        }

        // Données de l'admin
        $login = "admin";
        $passwordRaw = "admin"; 
        $passwordHash = password_hash($passwordRaw, PASSWORD_DEFAULT);
        $email = "admin@byflash.fr";

        try {
            // On utilise RESP_FORMATION car le rôle 'ADMIN' n'existe pas dans la définition ENUM de la table
            $sql = "INSERT INTO UTILISATEUR 
                    (login, motDePasse, emailUtilisateur, nomUtilisateur, prenomUtilisateur, genreUtilisateur, roleUtilisateur) 
                    VALUES (?, ?, ?, 'System', 'Admin', 'M', 'RESP_FORMATION')";
            
            $stmt = $pdo->prepare($sql);
            $stmt->execute([$login, $passwordHash, $email]);

            echo json_encode([
                "status" => "success", 
                "message" => "Utilisateur Admin créé",
                "info" => "Login: admin / Mdp: admin"
            ]);

        } catch (PDOException $e) {
            // Code 23000 correspond souvent à une violation de contrainte d'unicité (duplicata)
            if ($e->getCode() == 23000) {
                echo json_encode(["status" => "warning", "message" => "L'utilisateur admin existe déjà."]);
            } else {
                http_response_code(500);
                echo json_encode(["status" => "error", "message" => "Erreur SQL : " . $e->getMessage()]);
            }
        }
        break;

    case 'logout':
        session_destroy();
        echo json_encode(["status" => "success"]);
        break;


    case 'get_users':
        if (!isset($_SESSION['user_id'])) {
            http_response_code(401);
            echo json_encode(["status" => "error", "message" => "Non autorisé"]);
            exit;
        }

        $page = isset($_GET['page']) ? (int)$_GET['page'] : 1;
        $limit = isset($_GET['limit']) ? (int)$_GET['limit'] : 10;
        $search = isset($_GET['search']) ? trim($_GET['search']) : '';
        $offset = ($page - 1) * $limit;

        $pdo = getPDO($dbPath);
        
        $whereSQL = "";
        $params = [];
        if (!empty($search)) {
            $whereSQL = " WHERE nomUtilisateur LIKE ? OR prenomUtilisateur LIKE ? OR emailUtilisateur LIKE ?";
            $searchTerm = "%$search%";
            $params = [$searchTerm, $searchTerm, $searchTerm];
        }

        try {
            $countStmt = $pdo->prepare("SELECT COUNT(*) FROM UTILISATEUR" . $whereSQL);
            $countStmt->execute($params);
            $totalUsers = $countStmt->fetchColumn();

            $sql = "SELECT idUtilisateur, nomUtilisateur, prenomUtilisateur, emailUtilisateur, roleUtilisateur 
                    FROM UTILISATEUR" . $whereSQL . " ORDER BY idUtilisateur DESC LIMIT $limit OFFSET $offset";
            
            $stmt = $pdo->prepare($sql);
            $stmt->execute($params);
            $users = $stmt->fetchAll(PDO::FETCH_ASSOC);

            echo json_encode([
                "status" => "success",
                "data" => $users,
                "pagination" => [
                    "current" => $page,
                    "total_pages" => ceil($totalUsers / $limit),
                    "total_items" => $totalUsers,
                    "limit" => $limit
                ]
            ]);
        } catch (PDOException $e) {
            echo json_encode(["status" => "error", "message" => "Erreur SQL"]);
        }
        break;

    case 'create_user':
        // Vérification des droits Admin
        if (!isset($_SESSION['user_role']) || !in_array($_SESSION['user_role'], ['RESP_FORMATION', 'RESP_FILIERE'])) {
             http_response_code(403);
             echo json_encode(["status" => "error", "message" => "Accès refusé"]);
             exit;
        }

        $input = json_decode(file_get_contents('php://input'), true);
        
        // Validation des champs
        if (empty($input['email']) || empty($input['password']) || empty($input['nom']) || empty($input['prenom']) || empty($input['role'])) {
             echo json_encode(["status" => "error", "message" => "Tous les champs sont requis"]);
             exit;
        }

        $pdo = getPDO($dbPath);
        
        // Génération automatique du login (prenom.nom) pour la BDD
        $cleanNom = preg_replace('/[^a-zA-Z0-9]/', '', $input['nom']);
        $cleanPrenom = preg_replace('/[^a-zA-Z0-9]/', '', $input['prenom']);
        $login = strtolower(substr($cleanPrenom, 0, 1) . $cleanNom . rand(10,99));
        
        // Hachage du mot de passe
        $passHash = password_hash($input['password'], PASSWORD_DEFAULT);

        try {
            $sql = "INSERT INTO UTILISATEUR (login, motDePasse, emailUtilisateur, nomUtilisateur, prenomUtilisateur, roleUtilisateur) 
                    VALUES (?, ?, ?, ?, ?, ?)";
            $stmt = $pdo->prepare($sql);
            $stmt->execute([
                $login, 
                $passHash, 
                $input['email'], 
                $input['nom'], 
                $input['prenom'], 
                $input['role']
            ]);
            
            echo json_encode(["status" => "success", "message" => "Utilisateur créé avec succès"]);
        } catch (PDOException $e) {
            if ($e->getCode() == 23000) {
                 echo json_encode(["status" => "error", "message" => "Cet email existe déjà."]);
            } else {
                 echo json_encode(["status" => "error", "message" => "Erreur SQL : " . $e->getMessage()]);
            }
        }
        break;

    case 'admin_update_user':
        if (!isset($_SESSION['user_role']) || !in_array($_SESSION['user_role'], ['RESP_FORMATION', 'RESP_FILIERE'])) {
             http_response_code(403);
             echo json_encode(["status" => "error", "message" => "Accès refusé"]);
             exit;
        }

        $input = json_decode(file_get_contents('php://input'), true);
        
        if (empty($input['id']) || empty($input['email'])) {
            echo json_encode(["status" => "error", "message" => "Données incomplètes"]);
            exit;
        }

        $pdo = getPDO($dbPath);
        try {
            $sql = "UPDATE UTILISATEUR SET nomUtilisateur=?, prenomUtilisateur=?, emailUtilisateur=?, roleUtilisateur=? WHERE idUtilisateur=?";
            $stmt = $pdo->prepare($sql);
            $stmt->execute([
                $input['nom'],
                $input['prenom'],
                $input['email'],
                $input['role'],
                $input['id']
            ]);
            echo json_encode(["status" => "success", "message" => "Utilisateur modifié"]);
        } catch (PDOException $e) {
            echo json_encode(["status" => "error", "message" => "Erreur SQL : " . $e->getMessage()]);
        }
        break;

    case 'get_my_notes':
        if (!isset($_SESSION['user_id'])) {
            http_response_code(401);
            echo json_encode(["status" => "error", "message" => "Non connecté"]);
            exit;
        }

        $pdo = getPDO($dbPath);
        
        $stmt = $pdo->prepare("SELECT idEtudiant, idPromotion FROM ETUDIANT WHERE idUtilisateur = ?");
        $stmt->execute([$_SESSION['user_id']]);
        $student = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!$student) {
            echo json_encode(["status" => "error", "message" => "Dossier étudiant introuvable."]);
            exit;
        }

        $idEtudiant = $student['idEtudiant'];
        $idPromo = $student['idPromotion'];

        $sqlMatiere = "SELECT DISTINCT m.idMatiere, m.nomMatiere 
                       FROM MATIERE m 
                       JOIN NOTE n ON m.idMatiere = n.idMatiere 
                       WHERE n.idEtudiant = ?";
        $stmtMat = $pdo->prepare($sqlMatiere);
        $stmtMat->execute([$idEtudiant]);
        $matieres = $stmtMat->fetchAll(PDO::FETCH_ASSOC);

        $resultat = [];

        foreach ($matieres as $mat) {
            $idMat = $mat['idMatiere'];

            $stmtMoy = $pdo->prepare("SELECT SUM(ValeurNote * coefficientNotes) / SUM(coefficientNotes) as moy 
                                      FROM NOTE WHERE idEtudiant = ? AND idMatiere = ?");
            $stmtMoy->execute([$idEtudiant, $idMat]);
            $monMoyenne = number_format((float)$stmtMoy->fetchColumn(), 2);

            $sqlPromoStats = "
                SELECT 
                    AVG(moyenne_eleve) as promo_avg,
                    MIN(moyenne_eleve) as promo_min,
                    MAX(moyenne_eleve) as promo_max
                FROM (
                    SELECT SUM(ValeurNote * coefficientNotes) / SUM(coefficientNotes) as moyenne_eleve
                    FROM NOTE n
                    JOIN ETUDIANT e ON n.idEtudiant = e.idEtudiant
                    WHERE n.idMatiere = ? AND e.idPromotion = ?
                    GROUP BY n.idEtudiant
                ) as sous_req
            ";
            $stmtPromo = $pdo->prepare($sqlPromoStats);
            $stmtPromo->execute([$idMat, $idPromo]);
            $statsPromo = $stmtPromo->fetch(PDO::FETCH_ASSOC);

            $sqlRank = "
                SELECT COUNT(*) + 1 as rang
                FROM (
                    SELECT SUM(ValeurNote * coefficientNotes) / SUM(coefficientNotes) as moyenne_eleve
                    FROM NOTE n
                    JOIN ETUDIANT e ON n.idEtudiant = e.idEtudiant
                    WHERE n.idMatiere = ? AND e.idPromotion = ?
                    GROUP BY n.idEtudiant
                ) as sous_req
                WHERE moyenne_eleve > ?
            ";
            $stmtRank = $pdo->prepare($sqlRank);
            $stmtRank->execute([$idMat, $idPromo, $monMoyenne]);
            $rank = $stmtRank->fetchColumn();

            $stmtNotes = $pdo->prepare("SELECT * FROM NOTE WHERE idEtudiant = ? AND idMatiere = ? ORDER BY dateAjout DESC");
            $stmtNotes->execute([$idEtudiant, $idMat]);
            $notesBrutes = $stmtNotes->fetchAll(PDO::FETCH_ASSOC);
            
            $notesDetails = [];
            foreach($notesBrutes as $n) {
                $sqlDevoir = "
                    SELECT 
                        AVG(ValeurNote) as d_avg,
                        MIN(ValeurNote) as d_min,
                        MAX(ValeurNote) as d_max,
                        (SELECT COUNT(*) + 1 
                         FROM NOTE n2 
                         JOIN ETUDIANT e2 ON n2.idEtudiant = e2.idEtudiant
                         WHERE n2.idMatiere = ? 
                         AND n2.dateAjout = ? 
                         AND n2.coefficientNotes = ? 
                         AND e2.idPromotion = ?
                         AND n2.ValeurNote > ?
                        ) as d_rank
                    FROM NOTE n
                    JOIN ETUDIANT e ON n.idEtudiant = e.idEtudiant
                    WHERE n.idMatiere = ? 
                    AND n.dateAjout = ? 
                    AND n.coefficientNotes = ? 
                    AND e.idPromotion = ?
                ";
                
                $stmtDevoir = $pdo->prepare($sqlDevoir);
                $stmtDevoir->execute([
                    $idMat, $n['dateAjout'], $n['coefficientNotes'], $idPromo, $n['ValeurNote'],
                    $idMat, $n['dateAjout'], $n['coefficientNotes'], $idPromo 
                ]);
                $statsDevoir = $stmtDevoir->fetch(PDO::FETCH_ASSOC);

                $notesDetails[] = [
                    "valeur" => $n['ValeurNote'],
                    "coeff" => $n['coefficientNotes'],
                    "commentaire" => $n['commentaireNote'],
                    "date" => $n['dateAjout'],
                    "stats_devoir" => $statsDevoir
                ];
            }

            $resultat[] = [
                "matiere" => $mat['nomMatiere'],
                "ma_moyenne" => $monMoyenne,
                "classement_matiere" => $rank,
                "promo_stats" => $statsPromo,
                "notes" => $notesDetails
            ];
        }

        echo json_encode(["status" => "success", "data" => $resultat]);
        break;
    
    default:
        http_response_code(400);
        echo json_encode(["status" => "error", "message" => "Action invalide"]);
        break;
}
exit;
?>